import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { StravaAuthorizeUrlResponse, StravaConnectionStatus, StravaSyncImportResponse, StravaSyncPreviewResponse } from '../models/strava.model';
import { StreakService } from './streak.service';
import { MessageService } from './message.service';

@Injectable({ providedIn: 'root' })
export class StravaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/strava`;
  private readonly messageService = inject(MessageService);
  private readonly streakService = inject(StreakService);

  getConnectionStatus(): Observable<StravaConnectionStatus> {
    return this.http.get<StravaConnectionStatus>(`${this.baseUrl}/connection-status`);
  }

  getAuthorizeUrl(): Observable<StravaAuthorizeUrlResponse> {
    return this.http.get<StravaAuthorizeUrlResponse>(`${this.baseUrl}/authorize-url`);
  }

  redirectToAuthorize(): Observable<StravaAuthorizeUrlResponse> {
    return this.getAuthorizeUrl().pipe(
      tap(res => {
        window.location.href = res.authorizeUrl;
      })
    );
  }

  exchangeCode(code: string): Observable<StravaConnectionStatus> {
    return this.http.post<StravaConnectionStatus>(
      `${this.baseUrl}/exchange-code`,
      { code },
    );
  }

  syncPreview(): Observable<StravaSyncPreviewResponse> {
    return this.http.post<StravaSyncPreviewResponse>(`${this.baseUrl}/sync/preview`, {});
  }

  syncImport(stravaActivityIds: number[]): Observable<StravaSyncImportResponse> {
    return this.http.post<StravaSyncImportResponse>(
      `${this.baseUrl}/sync/import`,
      { stravaActivityIds },
    ).pipe(tap(res => {
      this.streakService.refresh();
      const n = res.importedCount;
      if (n === 0) {
        this.messageService.info('No new runs to import.');
        return;
      }
      this.messageService.success(
        n === 1
          ? "Run logged successfully - Don't forget to set RPE."
          : `${n} runs logged successfully - Don't forget to set RPE.`,
      );
    }));
  }

  disconnect(): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/connection`);
  }
}