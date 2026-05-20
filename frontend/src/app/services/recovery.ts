import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Recovery, RecoveryRequest } from '../models/recovery.model';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RecoveryService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/api/recovery`;

  getByDate(date: string): Observable<Recovery | null> {
    const params = new HttpParams().set('date', date);
    return this.http.get<Recovery>(`${this.apiUrl}/date`, { params });
  }

  getDateRange(startDate: string, endDate: string): Observable<Recovery[]> {
    const params = new HttpParams().set('startDate', startDate).set('endDate', endDate);
    return this.http.get<Recovery[]>(`${this.apiUrl}/range`, { params });
  }

  create(request: RecoveryRequest): Observable<Recovery> {
    return this.http.post<Recovery>(this.apiUrl, request);
  }

  update(id: number, request: RecoveryRequest): Observable<Recovery> {
    return this.http.put<Recovery>(`${this.apiUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}