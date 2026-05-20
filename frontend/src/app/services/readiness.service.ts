import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ReadinessScore } from '../models/readiness.model';

@Injectable({ providedIn: 'root' })
export class ReadinessService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/readiness`;

  getToday(): Observable<ReadinessScore> {
    return this.http.get<ReadinessScore>(`${this.baseUrl}/today`);
  }

  getHistory(): Observable<ReadinessScore[]> {
    return this.http.get<ReadinessScore[]>(`${this.baseUrl}/history`);
  }
}