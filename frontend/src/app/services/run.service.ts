import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { RunSession, RunSessionRequest } from '../models/run.model';

@Injectable({ providedIn: 'root' })
export class RunService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/runs`;

  getAll(): Observable<RunSession[]> {
    return this.http.get<RunSession[]>(this.baseUrl);
  }

  getById(id: number): Observable<RunSession> {
    return this.http.get<RunSession>(`${this.baseUrl}/${id}`);
  }

  getTodaysPlannedRun(): Observable<RunSession | null> {
    return this.http.get<RunSession | null>(`${this.baseUrl}/today`);
  }

  getRecentCompleted(limit = 4): Observable<RunSession[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<RunSession[]>(`${this.baseUrl}/recent`, { params });
  }

  getInRange(from: string, to: string): Observable<RunSession[]> {
    const params = new HttpParams().set('from', from).set('to', to);
    return this.http.get<RunSession[]>(`${this.baseUrl}/range`, { params });
  }

  create(request: RunSessionRequest): Observable<RunSession> {
    return this.http.post<RunSession>(this.baseUrl, request);
  }

  update(id: number, request: RunSessionRequest): Observable<RunSession> {
    return this.http.put<RunSession>(`${this.baseUrl}/${id}`, request);
  }
 
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}