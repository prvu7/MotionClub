import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Acwr, CareerMilestones, CumulativeDistance, Heatmap,PaceTrend, RunTypeBreakdown, VolumeComparison, SleepRpeCorrelation, TrainingAdherence } from '../models/analytics.model';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/analytics`;

  getVolumeComparison(windowDays: number): Observable<VolumeComparison> {
    const params = new HttpParams().set('windowDays', String(windowDays));
    return this.http.get<VolumeComparison>(`${this.baseUrl}/volume`, { params });
  }

  getAcwr(): Observable<Acwr> {
    return this.http.get<Acwr>(`${this.baseUrl}/acwr`);
  }

  getCumulativeDistance(windowDays: number): Observable<CumulativeDistance> {
    const params = new HttpParams().set('windowDays', String(windowDays));
    return this.http.get<CumulativeDistance>(`${this.baseUrl}/cumulative`, { params });
  }

  getPaceTrend(): Observable<PaceTrend> {
    return this.http.get<PaceTrend>(`${this.baseUrl}/pace-trend`);
  }

  getRunTypeBreakdown(): Observable<RunTypeBreakdown> {
    return this.http.get<RunTypeBreakdown>(`${this.baseUrl}/run-type-breakdown`);
  }

  getHeatmap(): Observable<Heatmap> {
    return this.http.get<Heatmap>(`${this.baseUrl}/heatmap`);
  }

  getSleepRpeCorrelation(): Observable<SleepRpeCorrelation> {
    return this.http.get<SleepRpeCorrelation>(`${this.baseUrl}/sleep-rpe`);
  }

  getCareerMilestones(): Observable<CareerMilestones> {
    return this.http.get<CareerMilestones>(`${this.baseUrl}/milestones`);
  }

  getWorkoutAdherence(): Observable<TrainingAdherence> {
    return this.http.get<TrainingAdherence>(`${this.baseUrl}/adherence`);
  }
}