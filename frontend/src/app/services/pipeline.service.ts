import { Injectable } from '@angular/core';
import { Client } from './client.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Pipeline {
  id: number;
  etape: string;
  commentaires: string;
  dateMiseAJour?: string;

  clientId?: number;
  prospectId?: number;

  nom?: string;
  prenom?: string;

  raisonSociale?: string;

  typeClient?: 'particulier' | 'professionnel';
  typeProspect?: 'particulier' | 'professionnel';

  availableEtapes?: string[];
  

  client?: Client & { polices?: any[] };
}


@Injectable({
  providedIn: 'root'
})
export class PipelineService {
  private api = "http://localhost:8081/pipelines";

  constructor(private http: HttpClient) { }

  getAll(): Observable<Pipeline[]> {
    return this.http.get<Pipeline[]>(this.api);
  }

  updateEtape(id: number, payload: Partial<Pipeline>): Observable<Pipeline> {
    // Tell TypeScript that the response is a Pipeline
    return this.http.put<Pipeline>(`${this.api}/${id}/etape`, payload);
  }

}