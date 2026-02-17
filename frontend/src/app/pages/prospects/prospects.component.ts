import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormControl, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import Swal from 'sweetalert2';

import { ProspectsService, Prospect, Representant } from '../../services/prospects.service';

@Component({
  selector: 'app-prospects',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HttpClientModule],
  templateUrl: './prospects.component.html',
  styleUrls: ['./prospects.component.css']
})
export class ProspectsComponent implements OnInit {

  prospects: Prospect[] = [];
  particulierProspects: Prospect[] = [];
  professionnelProspects: Prospect[] = [];

  prospectForm: FormGroup;
  searchControl: FormControl = new FormControl('');

  isPopupOpen = false;
  isEditMode = false;
  editingProspectId?: number;

  selectedTypeFilter: 'particulier' | 'professionnel' = 'particulier';

  currentPage: number = 0;
  totalPages: number = 0;

  typesAssurance = [
    'AUTO', 'MOTO', 'ACCIDENT_INDIVIDUEL', 'HABITATION', 'VOYAGE',
    'SANTE', 'EPARGNE_PREVOYANCE', 'LOISIR', 'ENTREPRISE'
  ];

  typesProspect = ['particulier', 'professionnel'];

  constructor(private service: ProspectsService, private fb: FormBuilder) {

    this.prospectForm = this.fb.group({
      typeProspect: ['particulier', Validators.required],
      nom: [''],
      prenom: [''],
      telephone: [''],
      email: [''],
      cin: [''],
      raisonSociale: [''],
      rc: [''],
      ville: [''],
      adresse: [''],
      representantNom: [''],
      representantPrenom: [''],
      representantEmail: [''],
      representantTelephone: [''],
      representantCin: [''],
      typeAssurance: ['', Validators.required]
    });

    // Update validators on typeProspect change
    this.prospectForm.get('typeProspect')?.valueChanges.subscribe(type => {
      this.setConditionalValidators(type);
    });
  }

  ngOnInit(): void {
    this.loadProspects();
    this.searchControl.valueChanges.subscribe(() => {
      this.currentPage = 0;
      this.loadProspects();
    });
    // initial validators
    this.setConditionalValidators('particulier');
  }

  get currentTypeProspect(): 'particulier' | 'professionnel' {
    return this.prospectForm.get('typeProspect')?.value as 'particulier' | 'professionnel';
  }

  /** ---------------- CONDITIONAL VALIDATORS ---------------- */
  private setConditionalValidators(type: 'particulier' | 'professionnel') {
    const allFields = [
      'nom', 'prenom', 'telephone', 'email', 'cin',
      'raisonSociale', 'rc', 'ville', 'adresse',
      'representantNom', 'representantPrenom', 'representantEmail', 'representantTelephone', 'representantCin'
    ];

    allFields.forEach(f => {
      this.prospectForm.get(f)?.clearValidators();
      this.prospectForm.get(f)?.updateValueAndValidity();
    });

    if (type === 'particulier') {
      this.prospectForm.get('nom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('prenom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('email')?.setValidators([Validators.required, Validators.email]);
      this.prospectForm.get('telephone')?.setValidators([Validators.required, Validators.pattern(/^\+?\d{10,15}$/)]);
      this.prospectForm.get('cin')?.setValidators([Validators.required, Validators.pattern(/^[A-Z0-9]{6,12}$/)]);
    } else if (type === 'professionnel') {
      this.prospectForm.get('raisonSociale')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('rc')?.setValidators([Validators.required, Validators.pattern(/^[0-9]+$/)]);
      this.prospectForm.get('ville')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('adresse')?.setValidators([Validators.required, Validators.minLength(5)]);

      this.prospectForm.get('representantNom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('representantPrenom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.prospectForm.get('representantEmail')?.setValidators([Validators.required, Validators.email]);
      this.prospectForm.get('representantTelephone')?.setValidators([Validators.required, Validators.pattern(/^\+?\d{10,15}$/)]);
      this.prospectForm.get('representantCin')?.setValidators([Validators.required, Validators.pattern(/^[A-Z0-9]{6,12}$/)]);
    }

    allFields.forEach(f => this.prospectForm.get(f)?.updateValueAndValidity());
  }

  /** ---------------- LOAD + SEARCH + PAGINATION ---------------- */
  loadProspects(page: number = 0) {
    const keyword = this.searchControl.value || '';

    this.service.search(this.selectedTypeFilter, keyword, page).subscribe(data => {
      this.particulierProspects = data.content.filter((p: Prospect) => p.typeProspect === 'particulier');

      this.professionnelProspects = data.content.filter((p: Prospect) => p.typeProspect === 'professionnel');

      this.totalPages = data.totalPages;
    });
  }

  changePage(page: number) {
    this.currentPage = page;
    this.loadProspects(page);
  }

  showParticulier() {
    this.selectedTypeFilter = 'particulier';
    this.currentPage = 0;
    this.loadProspects();
  }

  showProfessionnel() {
    this.selectedTypeFilter = 'professionnel';
    this.currentPage = 0;
    this.loadProspects();
  }

  /** ---------------- POPUP ---------------- */
  openAddPopup() {
    this.isPopupOpen = true;
    this.isEditMode = false;
    this.prospectForm.reset({ typeProspect: 'particulier', typeAssurance: '' });
    this.prospectForm.get('typeProspect')?.enable();
    this.setConditionalValidators('particulier');
  }

  openEditPopup(prospect: Prospect) {
    this.isPopupOpen = true;
    this.isEditMode = true;
    this.editingProspectId = prospect.id;

    const patchData: any = { ...prospect };

    if (prospect.representant) {
      patchData.representantNom = prospect.representant.nom;
      patchData.representantPrenom = prospect.representant.prenom;
      patchData.representantEmail = prospect.representant.email;
      patchData.representantTelephone = prospect.representant.telephone;
      patchData.representantCin = prospect.representant.cin;
    }

    this.prospectForm.patchValue(patchData);
    this.prospectForm.get('typeProspect')?.disable();
    this.setConditionalValidators(prospect.typeProspect ?? 'particulier');
  }

  closePopup() {
    this.isPopupOpen = false;
    this.prospectForm.get('typeProspect')?.enable();
  }

  /** ---------------- SAVE ---------------- */
  saveProspect() {
    if (this.prospectForm.invalid) {
      Swal.fire('Erreur', 'Veuillez remplir tous les champs requis correctement', 'error');
      return;
    }

    const formData = this.prospectForm.getRawValue();

    const prospectData: Prospect = {
      ...formData,
      representant: formData.typeProspect === 'professionnel'
        ? {
          nom: formData.representantNom,
          prenom: formData.representantPrenom,
          email: formData.representantEmail,
          telephone: formData.representantTelephone,
          cin: formData.representantCin
        } as Representant
        : undefined
    };

    const request$ = this.isEditMode && this.editingProspectId
      ? this.service.update(this.editingProspectId, prospectData)
      : this.service.create(prospectData);

    request$.subscribe({
      next: () => {
        this.loadProspects();
        this.closePopup();
        Swal.fire('Succès', `Prospect ${this.isEditMode ? 'modifié' : 'ajouté'} avec succès`, 'success');
      },
      error: (err) => {
        console.log(err);
        let msg = 'Erreur inconnue';
        if (err.status === 400 && err.error) {
          if (err.error.message) msg = err.error.message;
          else if (typeof err.error === 'string') msg = err.error;
        }
        Swal.fire('Erreur', msg, 'error');
      }
    });
  }

  /** ---------------- DELETE ---------------- */
  deleteProspect(id?: number) {
    if (!id) return;

    Swal.fire({
      title: 'Supprimer ce prospect ?',
      text: 'Cette action est irréversible',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      confirmButtonText: 'Oui, supprimer',
      cancelButtonText: 'Annuler'
    }).then(result => {
      if (result.isConfirmed) {
        this.service.delete(id).subscribe(() => {
          this.loadProspects();
          Swal.fire('Supprimé', 'Prospect supprimé avec succès', 'success');
        });
      }
    });
  }
}
