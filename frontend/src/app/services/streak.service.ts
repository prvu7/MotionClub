import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Streak, StreakCalendarDay } from '../models/streak.model';

@Injectable({ providedIn: 'root' })
export class StreakService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/streaks`;

  getStreak(): Observable<Streak> {
    return this.http.get<Streak>(this.baseUrl);
  }

  getCalendar(month: string): Observable<StreakCalendarDay[]> {
    return this.http.get<StreakCalendarDay[]>(`${this.baseUrl}/calendar`, {
      params: { month },
    });
  }
}