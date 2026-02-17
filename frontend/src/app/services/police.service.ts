import { Injectable } from '@angular/core';
import { Client } from './client.service';
import { HttpClient } from '@angular/common/http';

export interface Police {
  id: number;
  typeContrat: string;
  pdfPath: string;
  client: Client;
}


@Injectable({
  providedIn: 'root'
})
export class PoliceService {

  private api = `http://localhost:8081/polices`;

  constructor(private http: HttpClient) {}

  getAll() {
    return this.http.get<Police[]>(this.api);
  }

  create(police: Police) {
    return this.http.post<Police>(this.api, police);
  }

  update(id: number, police: Police) {
    return this.http.put<Police>(`${this.api}/${id}`, police);
  }

  delete(id: number) {
    return this.http.delete(`${this.api}/${id}`);
  }
}