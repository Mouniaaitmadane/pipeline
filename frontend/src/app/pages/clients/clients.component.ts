import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormControl, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import Swal from 'sweetalert2';
import { Client, ClientService, Police, Representant } from '../../services/client.service';

@Component({
  selector: 'app-clients',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HttpClientModule],
  templateUrl: './clients.component.html',
  styleUrls: ['./clients.component.css']
})
export class ClientsComponent implements OnInit {

  clients: Client[] = [];
  particulierClients: Client[] = [];
  professionnelClients: Client[] = [];

  clientForm: FormGroup;
  policeForm: FormGroup;
  searchControl: FormControl = new FormControl('');

  isPopupOpen = false;
  isEditMode = false;
  editingClientId?: number;

  selectedClient?: Client;
  selectedClientPolices: Police[] = [];
  isPolicesPopupOpen = false;
  selectedPdf?: File;

  clientTypeFilter: 'particulier' | 'professionnel' = 'particulier';

  currentPage: number = 0;
  totalPages: number = 0;

  constructor(private clientService: ClientService, private fb: FormBuilder) {

    // --- Client form
    this.clientForm = this.fb.group({
      typeClient: ['particulier', Validators.required],

      // Particulier fields
      nom: [''],
      prenom: [''],
      email: [''],
      telephone: [''],
      cin: [''],

      // Professionnel fields
      raisonSociale: [''],
      rc: [''],
      ville: [''],
      adresse: [''],

      representantNom: [''],
      representantPrenom: [''],
      representantEmail: [''],
      representantTelephone: [''],
      representantCin: ['']
    });

    // Update validators when typeClient changes
    this.clientForm.get('typeClient')?.valueChanges.subscribe(type => {
      if (type === 'particulier' || type === 'professionnel') {
        this.setConditionalValidators(type);
      }
    });

    // --- Police form
    this.policeForm = this.fb.group({
      typeContrat: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadClients();

    // Reactive search
    this.searchControl.valueChanges.subscribe(() => {
      this.currentPage = 0;
      this.loadClients(this.currentPage);
    });
  }

  // --- Getter with strict typing to fix undefined error
  get currentTypeClient(): 'particulier' | 'professionnel' {
    return this.clientForm.get('typeClient')?.value as 'particulier' | 'professionnel';
  }

  // ---------------- CONDITIONAL VALIDATORS ----------------
  private setConditionalValidators(type: 'particulier' | 'professionnel') {
    // Reset all validators first
    const allFields = [
      'nom', 'prenom', 'email', 'telephone', 'cin',
      'raisonSociale', 'rc', 'ville', 'adresse',
      'representantNom', 'representantPrenom', 'representantEmail', 'representantTelephone', 'representantCin'
    ];

    allFields.forEach(f => {
      this.clientForm.get(f)?.clearValidators();
      this.clientForm.get(f)?.updateValueAndValidity();
    });

    if (type === 'particulier') {
      this.clientForm.get('nom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('prenom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('email')?.setValidators([Validators.required, Validators.email]);
      this.clientForm.get('telephone')?.setValidators([
        Validators.required,
        Validators.pattern(/^\+?\d{10,15}$/) // phone with optional +, 10-15 digits
      ]);
      this.clientForm.get('cin')?.setValidators([
        Validators.required,
        Validators.pattern(/^[A-Z0-9]{6,12}$/) // CIN pattern: letters/numbers 6-12 chars
      ]);
    } else if (type === 'professionnel') {
      this.clientForm.get('raisonSociale')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('rc')?.setValidators([Validators.required, Validators.pattern(/^[0-9]+$/)]);
      this.clientForm.get('ville')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('adresse')?.setValidators([Validators.required, Validators.minLength(5)]);

      this.clientForm.get('representantNom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('representantPrenom')?.setValidators([Validators.required, Validators.minLength(2)]);
      this.clientForm.get('representantEmail')?.setValidators([Validators.required, Validators.email]);
      this.clientForm.get('representantTelephone')?.setValidators([
        Validators.required,
        Validators.pattern(/^\+?\d{10,15}$/)
      ]);
      this.clientForm.get('representantCin')?.setValidators([
        Validators.required,
        Validators.pattern(/^[A-Z0-9]{6,12}$/)
      ]);
    }

    // Update validity for all fields
    allFields.forEach(f => this.clientForm.get(f)?.updateValueAndValidity());
  }


  // ---------------- CLIENT LIST ----------------
  loadClients(page: number = 0) {
    const keyword = this.searchControl.value || '';
    this.clientService.search(this.clientTypeFilter, keyword, page).subscribe(data => {
      this.particulierClients = data.content.filter((c: Client) => c.typeClient === 'particulier');
      this.professionnelClients = data.content.filter((c: Client) => c.typeClient === 'professionnel');
      this.totalPages = data.totalPages;
    });
  }

  changePage(page: number) {
    this.currentPage = page;
    this.loadClients(page);
  }

  showParticulier() {
    this.clientTypeFilter = 'particulier';
    this.currentPage = 0;
    this.loadClients();
  }

  showProfessionnel() {
    this.clientTypeFilter = 'professionnel';
    this.currentPage = 0;
    this.loadClients();
  }

  // ---------------- CLIENT POPUP ----------------
  openAddPopup() {
    this.isPopupOpen = true;
    this.isEditMode = false;
    this.clientForm.reset({ typeClient: 'particulier' });
    this.clientForm.get('typeClient')?.enable();
    this.setConditionalValidators('particulier');
  }

  openEditPopup(client: Client) {
    this.isPopupOpen = true;
    this.isEditMode = true;
    this.editingClientId = client.id;

    const patchData: any = { ...client };
    if (client.representant) {
      patchData.representantNom = client.representant.nom;
      patchData.representantPrenom = client.representant.prenom;
      patchData.representantEmail = client.representant.email;
      patchData.representantTelephone = client.representant.telephone;
      patchData.representantCin = client.representant.cin;
    }

    this.clientForm.patchValue(patchData);
    this.clientForm.get('typeClient')?.disable();
    this.setConditionalValidators(client.typeClient ?? 'particulier');

  }

  closePopup() {
    this.isPopupOpen = false;
    this.clientForm.get('typeClient')?.enable();
  }

  saveClient() {
    if (this.clientForm.invalid) {
      Swal.fire('Erreur', 'Veuillez remplir correctement les champs obligatoires', 'error');
      return;
    }

    const formData = this.clientForm.getRawValue();
    const clientData: Client = {
      nom: formData.nom,
      prenom: formData.prenom,
      email: formData.email,
      telephone: formData.telephone,
      cin: formData.cin,
      raisonSociale: formData.raisonSociale,
      rc: formData.rc,
      ville: formData.ville,
      adresse: formData.adresse,
      representant: formData.typeClient === 'professionnel'
        ? {
          nom: formData.representantNom,
          prenom: formData.representantPrenom,
          email: formData.representantEmail,
          telephone: formData.representantTelephone,
          cin: formData.representantCin
        }
        : undefined
    };

    const request$ = this.isEditMode && this.editingClientId
      ? this.clientService.update(this.editingClientId, clientData)
      : this.clientService.create({ ...clientData, typeClient: formData.typeClient });

    request$.subscribe({
      next: () => {
        this.loadClients();
        this.closePopup();
        Swal.fire('Succès', `Client ${this.isEditMode ? 'modifié' : 'ajouté'} avec succès`, 'success');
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

  deleteClient(id?: number) {
    if (!id) return;
    Swal.fire({
      title: 'Supprimer ce client ?',
      text: 'Cette action est irréversible',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      confirmButtonText: 'Oui, supprimer',
      cancelButtonText: 'Annuler'
    }).then(result => {
      if (result.isConfirmed) {
        this.clientService.delete(id).subscribe(() => {
          this.loadClients();
          Swal.fire('Supprimé', 'Client supprimé avec succès', 'success');
        });
      }
    });
  }

  // ---------------- POLICES ----------------
  openPolicesPopup(client: Client) {
    this.selectedClient = client;
    this.clientService.getById(client.id!).subscribe(data => {
      this.selectedClientPolices = data.polices || [];
      this.isPolicesPopupOpen = true;
      this.policeForm.reset();
      this.selectedPdf = undefined;
    });
  }

  closePolicesPopup() {
    this.isPolicesPopupOpen = false;
    this.selectedClient = undefined;
  }

  deletePolice(p: Police) {
    if (!p.id) return;
    Swal.fire({
      title: 'Supprimer ce contrat ?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      confirmButtonText: 'Supprimer',
      cancelButtonText: 'Annuler'
    }).then(result => {
      if (result.isConfirmed) {
        this.clientService.deletePolice(p.id).subscribe(() => {
          this.selectedClientPolices = this.selectedClientPolices.filter(pol => pol.id !== p.id);
          this.loadClients();
          Swal.fire('Supprimé', 'Contrat supprimé avec succès', 'success');
        });
      }
    });
  }

  onPdfSelected(event: any) {
    this.selectedPdf = event.target.files[0];
  }

  getPdfUrl(path?: string) {
    if (!path) return '';
    const fileName = path.split('\\').pop();
    return `http://localhost:8081/uploads/${fileName}`;
  }

  addPolice() {
    if (!this.selectedClient || this.policeForm.invalid) return;
    const formData = new FormData();
    const policeData = { ...this.policeForm.value, clientId: this.selectedClient.id };
    formData.append('data', new Blob([JSON.stringify(policeData)], { type: 'application/json' }));
    if (this.selectedPdf) formData.append('file', this.selectedPdf);

    this.clientService.addPolice(formData).subscribe(p => {
      this.selectedClientPolices.push(p);
      this.policeForm.reset();
      this.selectedPdf = undefined;
      this.loadClients();
      Swal.fire('Succès', 'Contrat ajouté avec succès', 'success');
    });
  }
}
