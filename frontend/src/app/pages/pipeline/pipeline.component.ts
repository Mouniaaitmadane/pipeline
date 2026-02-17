import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormGroup, FormControl } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import Swal from 'sweetalert2';

import { PipelineService, Pipeline } from '../../services/pipeline.service';
import { ProspectsService } from '../../services/prospects.service';
import { ClientService } from '../../services/client.service';

interface PipelineDisplay extends Pipeline {
  displayName?: string;
  displayType?: 'particulier' | 'professionnel';
}

@Component({
  selector: 'app-pipelines',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HttpClientModule],
  templateUrl: './pipeline.component.html',
  styleUrls: ['./pipeline.component.css']
})
export class PipelineComponent implements OnInit {

  pipelines: PipelineDisplay[] = [];

  etapes = ["PROSPECT", "CONTACTE", "PROPOSITION", "NEGOCIATION", "SIGNE"];

  commentairesOptions: { [etape: string]: string[] } = {
    PROSPECT: ['Nouveau prospect', 'Intéressé', 'À relancer'],
    CONTACTE: ['Contact établi', 'Rendez-vous fixé', 'À suivre'],
    PROPOSITION: ['Proposition envoyée', 'En attente de retour', 'À ajuster'],
    NEGOCIATION: ['En négociation', 'Problème de prix', 'Conditions à discuter'],
    SIGNE: ['Contrat signé', 'Facturation en cours', 'Livraison prévue']
  };

  showModal = false;
  editingPipeline!: Pipeline;

  expandedEtapes: { [key: string]: boolean } = {};

  form: FormGroup = new FormGroup({
    etape: new FormControl(''),
    commentaires: new FormControl('')
  });

  constructor(
    private pipelineService: PipelineService,
    private prospectsService: ProspectsService,
    private clientsService: ClientService
  ) { }

  ngOnInit(): void {
    this.loadPipelines();

    // Update commentaires options when etape changes
    this.form.get('etape')?.valueChanges.subscribe(etape => {
      const options = this.commentairesOptions[etape];
      const current = this.form.get('commentaires')?.value;

      if (options?.length && (!current || !options.includes(current))) {
        this.form.get('commentaires')?.setValue(options[0]);
      }
    });
  }

  async loadPipelines() {
    this.pipelineService.getAll().subscribe({
      next: async data => {
        this.pipelines = data.map(p => ({ ...p }));

        for (let p of this.pipelines) {
          p.etape = (p.etape || '').toUpperCase().trim();

          if (p.prospectId) {
            const prospect = await firstValueFrom(this.prospectsService.getById(p.prospectId));
            if (prospect) {
              p.displayName = prospect.typeProspect === 'professionnel'
                ? prospect.raisonSociale
                : `${prospect.nom} ${prospect.prenom}`;
              p.displayType = prospect.typeProspect;
            }
          }

          if (p.clientId) {
            const client = await firstValueFrom(this.clientsService.getById(p.clientId));
            if (client) {
              p.displayName = client.typeClient === 'professionnel'
                ? client.raisonSociale
                : `${client.nom} ${client.prenom}`;
              p.displayType = client.typeClient;
              p.client = client;
            }
          }

          const index = this.etapes.indexOf(p.etape);
          p.availableEtapes = index >= 0 ? this.etapes.slice(index) : this.etapes;
        }
      },
      error: err => console.error('Failed to load pipelines', err)
    });
  }

  getPipelinesByEtape(etape: string) {
    return this.pipelines
      .filter(p => p.etape === etape)
      .sort((a, b) => new Date(b.dateMiseAJour || '').getTime() - new Date(a.dateMiseAJour || '').getTime());
  }

  getPipelineName(p: PipelineDisplay) {
    return p.displayName || '';
  }

  getVisiblePipelines(etape: string) {
    const list = this.getPipelinesByEtape(etape);
    return this.expandedEtapes[etape] ? list : list.slice(0, 4);
  }

  toggleEtape(etape: string) {
    this.expandedEtapes[etape] = !this.expandedEtapes[etape];
  }

  hasMoreThanFour(etape: string) {
    return this.getPipelinesByEtape(etape).length > 4;
  }

  getCountByEtape(etape: string): number {
    return this.pipelines.filter(p => p.etape === etape).length;
  }


  openModifier(pipeline: PipelineDisplay) {
    if (pipeline.etape === 'SIGNE') {
      Swal.fire('Info', 'Pipeline déjà signé', 'info');
      return;
    }


    this.editingPipeline = { ...pipeline };

    const defaultComment =
      pipeline.commentaires ||
      this.commentairesOptions[pipeline.etape]?.[0] ||
      '';

    this.form.setValue({
      etape: pipeline.etape,
      commentaires: defaultComment
    });

    this.showModal = true;
  }

  cancelModifier() {
    this.showModal = false;
  }

  saveModifier() {
    const nouvelleEtapeStr = this.form.get('etape')?.value;
    const nouveauxCommentaires = this.form.get('commentaires')?.value;

    const etapeNormalized = nouvelleEtapeStr?.toUpperCase().trim();
    const etapeCurrent = this.editingPipeline.etape?.toUpperCase().trim();

    const payload: any = { commentaires: nouveauxCommentaires };
    if (etapeNormalized && etapeNormalized !== etapeCurrent) {
      payload.etape = etapeNormalized;
    }

    this.pipelineService.updateEtape(this.editingPipeline.id, payload).subscribe({
      next: (updatedPipeline) => {
        const i = this.pipelines.findIndex(p => p.id === this.editingPipeline.id);
        if (i >= 0) this.pipelines[i] = { ...this.pipelines[i], ...updatedPipeline };

        this.showModal = false;
        Swal.fire('Succès', 'Pipeline mis à jour', 'success');

      },
      error: (err) => {
        console.error('Backend error:', err);
        Swal.fire('Erreur', 'Impossible de mettre à jour !', 'error');
        this.showModal = false;
      }
    });
  }
}
