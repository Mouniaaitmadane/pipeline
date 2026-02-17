import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, throwError } from 'rxjs';

export interface Police {
  id: number;
  typeContrat: string;
  pdfPath: string;
  client: Client;
}

export interface Representant {
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  cin: string;
}

export interface Client {
  id?: number;
  typeClient?: 'particulier' | 'professionnel'; 
  nom?: string;
  prenom?: string;
  telephone?: string;
  email?: string;
  cin?: string;

  raisonSociale?: string;
  rc?: string;
  ville?: string;
  adresse?: string;

  representant?: Representant;

  dateCreation?: string;
  polices?: Police[];
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  private api = `http://localhost:8081/clients`;
  private policeApi = `http://localhost:8081/polices`;

  constructor(private http: HttpClient) { }

  getAll(): Observable<Client[]> {
    return this.http.get<Client[]>(this.api);
  }

  getById(id: number): Observable<Client> {
    return this.http.get<Client>(`${this.api}/${id}`);
  }

  search(typeClient: 'particulier' | 'professionnel', keyword: string, page: number) {
    return this.http.get<any>(`${this.api}/search`, {
      params: { typeClient, keyword, page }
    });
  }


  create(client: Client): Observable<Client> {
    return this.http.post<Client>(this.api, client)
      .pipe(
        catchError(err => throwError(() => err))
      );
  }


  update(id: number, client: Client): Observable<Client> {
    return this.http.put<Client>(`${this.api}/${id}`, client);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }

  addPolice(formData: FormData): Observable<Police> {
    return this.http.post<Police>(this.policeApi, formData);
  }

  deletePolice(id: number): Observable<void> {
    return this.http.delete<void>(`${this.policeApi}/${id}`);
  }

  getPdfUrl(path?: string): string {
    if (!path) return '';
    const fileName = path.split('\\').pop();
    return `http://localhost:8081/uploads/${fileName}`;
  }
}
