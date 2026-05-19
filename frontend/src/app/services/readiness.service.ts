import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ReadinessResponse } from '../models/readiness.model';

@Injectable({ providedIn: 'root' })
export class ReadinessService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/readiness`;

  calculate(date?: string): Observable<ReadinessResponse> {
    let params = new HttpParams();
    if (date) params = params.set('date', date);
    return this.http.post<ReadinessResponse>(`${this.baseUrl}/calculate`, null, { params });
  }

  getByDate(date: string): Observable<ReadinessResponse> {
    return this.http.get<ReadinessResponse>(`${this.baseUrl}/date/${date}`);
  }
}