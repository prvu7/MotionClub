import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Streak, StreakCalendarDay } from '../models/streak.model';
import { MessageService } from './message.service';

@Injectable({ providedIn: 'root' })
export class StreakService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/streaks`;
  private readonly messageService = inject(MessageService);

  readonly streak = signal<Streak | null>(null);

  getStreak(): Observable<Streak> {
    return this.http.get<Streak>(this.baseUrl).pipe(
      tap(s => {
        const prev = this.streak();
        this.streak.set(s);
        if (s.isTodayCompleted && prev && !prev.isTodayCompleted) {
          this.messageService.success(`Perfect day! Current streak: ${s.currentStreak} day${s.currentStreak === 1 ? '' : 's'}.`);
        }
      }),
    );
  }

  getCalendar(month: string): Observable<StreakCalendarDay[]> {
    return this.http.get<StreakCalendarDay[]>(`${this.baseUrl}/calendar`, {
      params: { month },
    });
  }

  markRestDay(): Observable<Streak> {
    return this.http
      .post<Streak>(`${this.baseUrl}/rest-day`, {})
      .pipe(tap(s => this.streak.set(s)));
  }

  refresh(): void {
    this.getStreak().subscribe();
  }
}