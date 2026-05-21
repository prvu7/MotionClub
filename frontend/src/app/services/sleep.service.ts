import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Sleep, SleepRequest } from '../models/sleep.model';
import { StreakService } from './streak.service';

@Injectable({ providedIn: 'root' })
export class SleepService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/sleep`;
  private readonly streakService = inject(StreakService);

  getHistory(): Observable<Sleep[]> {
    return this.http.get<Sleep[]>(this.baseUrl);
  }

  getLatest(): Observable<Sleep | null> {
    return this.http.get<Sleep | null>(`${this.baseUrl}/latest`);
  }

  getLastWeek(): Observable<Sleep[]> {
    return this.http.get<Sleep[]>(`${this.baseUrl}/week`);
  }

  getByDate(date: string): Observable<Sleep | null> {
    return this.http.get<Sleep | null>(`${this.baseUrl}/date/${date}`);
  }

  create(request: SleepRequest): Observable<Sleep> {
    return this.http.post<Sleep>(this.baseUrl, request).pipe(tap(() => this.streakService.refresh()));
  }

  update(id: number, request: SleepRequest): Observable<Sleep> {
    return this.http.put<Sleep>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}