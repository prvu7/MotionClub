import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PlannedRun, PlannedRunRequest } from '../models/planned-run.model';

@Injectable({ providedIn: 'root' })
export class PlannedRunService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/runs/planned`;

  getWindow(): Observable<PlannedRun[]> {
    return this.http.get<PlannedRun[]>(this.baseUrl);
  }

  create(request: PlannedRunRequest): Observable<PlannedRun> {
    return this.http.post<PlannedRun>(this.baseUrl, request);
  }

  update(id: number, request: PlannedRunRequest): Observable<PlannedRun> {
    return this.http.put<PlannedRun>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}