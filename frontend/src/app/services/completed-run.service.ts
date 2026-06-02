import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CompletedRun,
  CompletedRunSlice,
  CompletedRunUpdateRequest,
} from '../models/completed-run.model';

@Injectable({ providedIn: 'root' })
export class CompletedRunService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/runs/completed`;

    list(limit: number, offset: number, since?: string): Observable<CompletedRunSlice> {
      let params = new HttpParams()
        .set('limit', String(limit))
        .set('offset', String(offset));

      if (since) {
        params = params.set('since', since);
      }

      return this.http.get<CompletedRunSlice>(this.baseUrl, { params });
    }

  getById(id: number): Observable<CompletedRun> {
    return this.http.get<CompletedRun>(`${this.baseUrl}/${id}`);
  }

  update(id: number, request: CompletedRunUpdateRequest): Observable<CompletedRun> {
    return this.http.put<CompletedRun>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}