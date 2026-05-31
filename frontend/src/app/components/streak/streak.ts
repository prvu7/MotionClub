import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { StreakService } from '../../services/streak.service';
import { Streak, StreakCalendarDay } from '../../models/streak.model';

interface ChecklistItem {
  key: 'training' | 'nutrition' | 'sleep' | 'dose';
  label: string;
  icon: string;
  route: string;
  done: boolean;
}

interface CalendarCell {
  date: string | null;
  dayNumber: number | null;
  loggedCount: number;
  isPerfect: boolean;
  level: 'none' | 'partial' | 'perfect';
  isToday: boolean;
  isFuture: boolean;
}

interface ChecklistItem {
  key: 'training' | 'nutrition' | 'sleep' | 'dose';
  label: string;
  icon: string;
  route: string;
  done: boolean;
}

interface CalendarCell {
  date: string | null;
  dayNumber: number | null;
  loggedCount: number;
  isPerfect: boolean;
  isRestDay: boolean;
  level: 'none' | 'partial' | 'perfect';
  isToday: boolean;
  isFuture: boolean;
}

@Component({
  selector: 'app-streaks',
  imports: [CommonModule, RouterLink],
  templateUrl: './streak.html',
  styleUrl: './streak.scss',
})
export class StreaksPage implements OnInit {
  private readonly streakService = inject(StreakService);

  protected readonly streak = signal<Streak | null>(null);
  protected readonly calendar = signal<StreakCalendarDay[]>([]);
  protected readonly loading = signal<boolean>(true);
  protected readonly error = signal<boolean>(false);

  protected readonly viewMonth = signal<string>(this.currentMonthIso());
  protected readonly loadingCalendar = signal<boolean>(false);

  private readonly todayIso = this.toIso(new Date());

  protected readonly checklist = computed<ChecklistItem[]>(() => {
    const s = this.streak();
    const isRestDay = !!s?.restDay;
    const trainingDone = !!s?.trainingLogged || isRestDay;
    return [
      { key: 'training', label: 'Training', icon: 'ti-run', route: '/training', done: trainingDone },
      { key: 'nutrition', label: 'Nutrition', icon: 'ti-apple', route: '/nutrition', done: !!s?.nutritionLogged },
      { key: 'sleep',     label: 'Sleep',     icon: 'ti-moon',  route: '/sleep',     done: !!s?.sleepLogged },
      { key: 'dose',      label: 'Dose',      icon: 'ti-pill',  route: '/dose',      done: !!s?.doseLogged },
    ];
  });

  protected readonly completedCount = computed<number>(
    () => this.checklist().filter(i => i.done).length
  );

  protected readonly isPerfectToday = computed<boolean>(
    () => !!this.streak()?.isTodayCompleted
  );

  protected readonly showRestDayAction = computed<boolean>(() => {
    const s = this.streak();
    return !!s && !s.trainingLogged && !s.restDay;
  });

  protected readonly showYesterdayBanner = computed<boolean>(() => {
    const s = this.streak();
    if (!s || s.isTodayCompleted) return false;
    if (!s.lastPerfectDate) return false;
    const yesterday = this.toIso(this.addDays(new Date(), -1));
    return s.lastPerfectDate === yesterday;
  });

  protected readonly showAtRiskBanner = computed<boolean>(() => {
    const s = this.streak();
    if (!s || s.isTodayCompleted) return false;
    if (s.currentStreak <= 0) return false;
    const hour = new Date().getHours();
    return hour >= 18;
  });

  protected readonly bannerMode = computed<'at-risk' | 'yesterday' | null>(() => {
    if (this.showAtRiskBanner()) return 'at-risk';
    if (this.showYesterdayBanner()) return 'yesterday';
    return null;
  });

  protected readonly viewMonthLabel = computed<string>(() => {
    const [y, m] = this.viewMonth().split('-').map(Number);
    return new Date(y, m - 1, 1).toLocaleDateString(undefined, {
      month: 'long',
      year: 'numeric',
    });
  });

  protected readonly canGoNextMonth = computed<boolean>(
    () => this.viewMonth() < this.currentMonthIso()
  );

  protected readonly calendarCells = computed<CalendarCell[]>(() => {
    const month = this.viewMonth();
    const [year, monthNum] = month.split('-').map(Number);
    const firstDay = new Date(year, monthNum - 1, 1);
    const daysInMonth = new Date(year, monthNum, 0).getDate();

    const jsDow = firstDay.getDay(); // 0=Sun..6=Sat
    const mondayBasedDow = (jsDow + 6) % 7;

    const byDate = new Map(this.calendar().map(d => [d.date, d]));
    const cells: CalendarCell[] = [];

    for (let i = 0; i < mondayBasedDow; i++) {
      cells.push({
        date: null,
        dayNumber: null,
        loggedCount: 0,
        isPerfect: false,
        isRestDay: false,
        level: 'none',
        isToday: false,
        isFuture: false,
      });
    }

    for (let day = 1; day <= daysInMonth; day++) {
      const iso = `${month}-${String(day).padStart(2, '0')}`;
      const entry = byDate.get(iso);
      const count = entry?.loggedCount ?? 0;
      const isPerfect = entry?.isPerfect ?? false;
      const level: CalendarCell['level'] =
        count === 0 ? 'none' : isPerfect ? 'perfect' : 'partial';

      cells.push({
        date: iso,
        dayNumber: day,
        loggedCount: count,
        isPerfect,
        isRestDay: entry?.isRestDay ?? false,
        level,
        isToday: iso === this.todayIso,
        isFuture: iso > this.todayIso,
      });
    }

    return cells;
  });

  ngOnInit(): void {
    this.loadAll();
  }

  protected prevMonth(): void {
    this.viewMonth.set(this.shiftMonth(this.viewMonth(), -1));
    this.loadCalendar();
  }

  protected nextMonth(): void {
    if (!this.canGoNextMonth()) return;
    this.viewMonth.set(this.shiftMonth(this.viewMonth(), 1));
    this.loadCalendar();
  }

  protected cellClasses(cell: CalendarCell): string {
    if (cell.date === null) return 'invisible';
    if (cell.isFuture) {
      return 'bg-mc-bg/40 text-mc-text-faint ring-1 ring-mc-border/40';
    }
    const base = 'ring-1 ring-mc-border/60';
    switch (cell.level) {
      case 'perfect':
        return `bg-mc-accent text-mc-bg font-semibold ${base} ring-mc-accent`;
      case 'partial':
        return `bg-mc-accent/25 text-mc-text ${base}`;
      default:
        return `bg-mc-bg text-mc-text-faint ${base}`;
    }
  }

  protected cellTooltip(cell: CalendarCell): string {
    if (cell.date === null) return '';
    if (cell.isFuture) return 'Upcoming';
    if (cell.level === 'none') return 'Nothing logged';
    if (cell.level === 'perfect') {
      return cell.isRestDay ? 'Perfect day - rest day' : 'Perfect day - all 4 logged';
    }
    return cell.isRestDay
      ? `${cell.loggedCount} of 4 logged - rest day`
      : `${cell.loggedCount} of 4 logged`;
  }

  private loadAll(): void {
    this.loading.set(true);
    this.error.set(false);

    forkJoin({
      streak: this.streakService.getStreak().pipe(catchError(() => of(null))),
      calendar: this.streakService.getCalendar(this.viewMonth())
                  .pipe(catchError(() => of([] as StreakCalendarDay[]))),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ streak, calendar }) => {
        if (!streak) {
          this.error.set(true);
          return;
        }
        this.streak.set(streak);
        this.calendar.set(calendar);
      });
  }

  private loadCalendar(): void {
    this.loadingCalendar.set(true);
    this.streakService.getCalendar(this.viewMonth())
      .pipe(
        catchError(() => of([] as StreakCalendarDay[])),
        finalize(() => this.loadingCalendar.set(false)),
      )
      .subscribe(c => this.calendar.set(c));
  }

  protected markRestDay(): void {
    this.streakService.markRestDay().subscribe({
      next: (s) => {
        this.streak.set(s);
        this.loadCalendar();
      },
      error: (err) => console.error('Failed to mark rest day', err),
    });
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private addDays(d: Date, days: number): Date {
    const out = new Date(d);
    out.setDate(out.getDate() + days);
    return out;
  }

  private currentMonthIso(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  }

  private shiftMonth(monthIso: string, delta: number): string {
    const [y, m] = monthIso.split('-').map(Number);
    const d = new Date(y, m - 1 + delta, 1);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  }
}