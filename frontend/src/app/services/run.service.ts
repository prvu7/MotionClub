import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { RunSession } from '../models/run.model';

@Injectable({ providedIn: 'root' })
export class RunService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/runs`;

  getAll(): Observable<RunSession[]> {
    return this.http.get<RunSession[]>(this.baseUrl);
  }

  getTodaysPlannedRun(): Observable<RunSession | null> {
    return this.http.get<RunSession | null>(`${this.baseUrl}/today`);
  }

  getRecentCompleted(limit = 4): Observable<RunSession[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<RunSession[]>(`${this.baseUrl}/recent`, { params });
  }
}