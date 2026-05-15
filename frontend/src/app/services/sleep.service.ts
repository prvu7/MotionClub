import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Sleep } from '../models/sleep.model';

@Injectable({ providedIn: 'root' })
export class SleepService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/sleep`;

  getHistory(): Observable<Sleep[]> {
    return this.http.get<Sleep[]>(this.baseUrl);
  }

  getLatest(): Observable<Sleep | null> {
    return this.http.get<Sleep | null>(`${this.baseUrl}/latest`);
  }

  getLastWeek(): Observable<Sleep[]> {
    return this.http.get<Sleep[]>(`${this.baseUrl}/week`);
  }
}