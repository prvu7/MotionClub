import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Dose, DoseActivity, DoseRequest, DoseWeekSummary } from '../models/dose.model';
import { StreakService } from './streak.service';

@Injectable({ providedIn: 'root' })
export class DoseService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/dose`;
  private readonly streakService = inject(StreakService);
  
  getActivities(): Observable<DoseActivity[]> {
    return this.http.get<DoseActivity[]>(`${this.baseUrl}/activities`);
  }

  getByDate(date: string): Observable<Dose[]> {
    return this.http.get<Dose[]>(`${this.baseUrl}/date/${date}`);
  }

  getWeekSummary(): Observable<DoseWeekSummary> {
    return this.http.get<DoseWeekSummary>(`${this.baseUrl}/week-summary`);
  }

  create(request: DoseRequest): Observable<Dose> {
    return this.http.post<Dose>(this.baseUrl, request).pipe(tap(() => this.streakService.refresh()));
  }

  update(id: number, request: DoseRequest): Observable<Dose> {
    return this.http.put<Dose>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}