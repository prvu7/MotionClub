import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CoachSummary } from '../models/coach.model';

@Injectable({ providedIn: 'root' })
export class CoachService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/coach`;

  getToday(): Observable<CoachSummary> {
    return this.http.get<CoachSummary>(`${this.baseUrl}/today`);
  }

  generateToday(): Observable<CoachSummary> {
    return this.http.post<CoachSummary>(`${this.baseUrl}/today/generate`, {});
  }
}