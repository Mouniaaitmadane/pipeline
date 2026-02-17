import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Representant {
  nom?: string;
  prenom?: string;
  email?: string;
  telephone?: string;
  cin?: string;
}

export interface Prospect {
  id?: number;
  nom?: string;
  prenom?: string;
  telephone?: string;
  email?: string;
  typeAssurance?: string;
  typeProspect?: 'particulier' | 'professionnel';
  cin?: string;
  raisonSociale?: string;
  rc?: string;
  ville?: string;
  adresse?: string;
  representant?: Representant;
}

@Injectable({
  providedIn: 'root'
})
export class ProspectsService {
  private api = 'http://localhost:8081/prospects';

  constructor(private http: HttpClient) { }

  getAll(): Observable<Prospect[]> {
    return this.http.get<Prospect[]>(this.api);
  }

  getById(id: number): Observable<Prospect> {
    return this.http.get<Prospect>(`${this.api}/${id}`);
  }

  search(typeProspect: 'particulier' | 'professionnel', keyword: string, page: number = 0): Observable<any> {
    let params = new HttpParams()
      .set('typeProspect', typeProspect)
      .set('keyword', keyword)
      .set('page', page.toString());
    return this.http.get<any>(`${this.api}/search`, { params });
  }

  create(prospect: Prospect): Observable<Prospect> {
    return this.http.post<Prospect>(this.api, prospect);
  }

  update(id: number, prospect: Prospect): Observable<Prospect> {
    return this.http.put<Prospect>(`${this.api}/${id}`, prospect);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}
