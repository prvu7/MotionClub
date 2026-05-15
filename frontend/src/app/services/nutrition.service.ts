import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { NutritionSummary } from '../models/nutrition.model';

@Injectable({ providedIn: 'root' })
export class NutritionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/nutrition`;

  getDailySummary(date: string): Observable<NutritionSummary> {
    return this.http.get<NutritionSummary>(`${this.baseUrl}/summary/${date}`);
  }
}