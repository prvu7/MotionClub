import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

import { Auth } from '../../services/auth.service';
import { ReadinessService } from '../../services/readiness.service';
import { RunService } from '../../services/run.service';
import { SleepService } from '../../services/sleep.service';
import { NutritionService } from '../../services/nutrition.service';

import { ReadinessScore } from '../../models/readiness.model';
import { RunSession } from '../../models/run.model';
import { Sleep } from '../../models/sleep.model';
import { NutritionSummary } from '../../models/nutrition.model';

import {
  formatDistance,
  formatPace,
  formatDurationMinutes,
  formatSleepDuration,
  sleepQualityLabel,
  formatDayShort,
  mondayBasedWeekdayIndex,
  todayIso,
  runTypeLabel,
} from '../../utils/format';

interface TodaysWorkoutVm {
  runType: string;
  distance: string;
  durationMinutes: number;
  avgPace: string;
  caloriesBurned: number;
  routeName: string;
}

interface NutritionVm {
  caloriesConsumed: number;
  caloriesGoal: number;
  protein: { value: number; goal: number };
  carbs:   { value: number; goal: number };
  fat:     { value: number; goal: number };
  mealsLogged: number;
}

interface SleepVm {
  durationLabel: string;
  qualityScore: number;
  qualityLabel: string;
  bars: number[];
  today: number;
}

interface ReadinessVm {
  score: number;
  status: string;
  effort: number;
  nutrition: number;
  recovery: number;
}

interface ActivityVm {
  type: string;
  icon: string;
  color: 'accent' | 'accent-soft' | 'cool';
  day: string;
  distance: string;
  pace: string;
}

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {
  private readonly auth = inject(Auth);
  private readonly readinessService = inject(ReadinessService);
  private readonly runService = inject(RunService);
  private readonly sleepService = inject(SleepService);
  private readonly nutritionService = inject(NutritionService);

  protected readonly userName = computed(
    () => this.auth.currentUser()?.firstName ?? 'Runner'
  );

  protected readonly loadingReadiness = signal(true);
  protected readonly loadingTodaysWorkout = signal(true);
  protected readonly loadingNutrition = signal(true);
  protected readonly loadingSleep = signal(true);
  protected readonly loadingRecent = signal(true);

  protected readonly errorReadiness = signal(false);
  protected readonly errorTodaysWorkout = signal(false);
  protected readonly errorNutrition = signal(false);
  protected readonly errorSleep = signal(false);
  protected readonly errorRecent = signal(false);

  protected readonly readiness = signal<ReadinessVm | null>(null);
  protected readonly todaysWorkout = signal<TodaysWorkoutVm | null>(null);
  protected readonly nutrition = signal<NutritionVm | null>(null);
  protected readonly sleep = signal<SleepVm | null>(null);
  protected readonly recentActivities = signal<ActivityVm[]>([]);

  protected readonly readinessIncompleteMessage = signal<string | null>(null);

  protected readonly READINESS_CIRCUMFERENCE = 2 * Math.PI * 56;
  protected readonly NUTRITION_CIRCUMFERENCE = 2 * Math.PI * 46;

  ngOnInit(): void {
    this.loadAll();
  }

  private loadAll(): void {
    const today = todayIso();

    this.loadReadiness(today);
    this.loadTodaysWorkout();
    this.loadNutrition(today);
    this.loadSleep();
    this.loadRecentActivities();
  }

  private loadReadiness(date: string): void {
  this.loadingReadiness.set(true);
  this.errorReadiness.set(false);
  this.readinessIncompleteMessage.set(null);

  this.readinessService.getByDate(date).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 400) {
        const msg = typeof err.error?.message === 'string'
          ? err.error.message
          : 'Log your meals, sleep, and recovery to see your readiness score.';
        this.readinessIncompleteMessage.set(msg);
      } else {
        this.errorReadiness.set(true);
      }
      return of(null);
    }),
    finalize(() => this.loadingReadiness.set(false)),
  ).subscribe(r => {
    if (r) this.readiness.set(this.toReadinessVm(r));
  });
}

  private loadTodaysWorkout(): void {
    this.loadingTodaysWorkout.set(true);
    this.errorTodaysWorkout.set(false);
    this.runService.getTodaysPlannedRun().pipe(
      catchError(() => {
        this.errorTodaysWorkout.set(true);
        return of(null);
      }),
      finalize(() => this.loadingTodaysWorkout.set(false)),
    ).subscribe(run => {
      this.todaysWorkout.set(run ? this.toTodaysWorkoutVm(run) : null);
    });
  }

  private loadNutrition(date: string): void {
    this.loadingNutrition.set(true);
    this.errorNutrition.set(false);
    this.nutritionService.getDailySummary(date).pipe(
      catchError(() => {
        this.errorNutrition.set(true);
        return of(null);
      }),
      finalize(() => this.loadingNutrition.set(false)),
    ).subscribe(n => {
      if (n) this.nutrition.set(this.toNutritionVm(n));
    });
  }

  private loadSleep(): void {
    this.loadingSleep.set(true);
    this.errorSleep.set(false);
    forkJoin({
      latest: this.sleepService.getLatest().pipe(catchError(() => of(null))),
      week: this.sleepService.getLastWeek().pipe(catchError(() => of([] as Sleep[]))),
    }).pipe(
      finalize(() => this.loadingSleep.set(false)),
    ).subscribe(({ latest, week }) => {
      if (!latest && week.length === 0) {
        this.errorSleep.set(true);
        return;
      }
      this.sleep.set(this.toSleepVm(latest, week));
    });
  }

  private loadRecentActivities(): void {
    this.loadingRecent.set(true);
    this.errorRecent.set(false);
    this.runService.getRecentCompleted(4).pipe(
      catchError(() => {
        this.errorRecent.set(true);
        return of([] as RunSession[]);
      }),
      finalize(() => this.loadingRecent.set(false)),
    ).subscribe(runs => {
      this.recentActivities.set(runs.map(r => this.toActivityVm(r)));
    });
  }

  private toReadinessVm(r: ReadinessScore): ReadinessVm {
    return {
      score: r.totalScore,
      status: this.readinessStatusLabel(r.totalScore),
      effort: r.effortScore,
      nutrition: r.nutritionScore,
      recovery: r.recoveryScore,
    };
  }

  private readinessStatusLabel(score: number): string {
    if (score >= 80) return 'Ready to train';
    if (score >= 60) return 'Train with care';
    if (score >= 40) return 'Easy day';
    return 'Rest recommended';
  }

  private toTodaysWorkoutVm(r: RunSession): TodaysWorkoutVm {
    return {
      runType: runTypeLabel(r.runType),
      distance: formatDistance(r.distanceM),
      durationMinutes: formatDurationMinutes(r.durationSeconds),
      avgPace: formatPace(r.avgPaceSecondsPerKm),
      caloriesBurned: r.caloriesBurned ?? 0,
      routeName: r.routeName ?? 'No route',
    };
  }

  private toNutritionVm(n: NutritionSummary): NutritionVm {
    return {
      caloriesConsumed: n.caloriesConsumed,
      caloriesGoal: n.caloriesTarget,
      protein: { value: Math.round(n.proteinConsumedG), goal: Math.round(n.proteinTargetG) },
      carbs:   { value: Math.round(n.carbsConsumedG),   goal: Math.round(n.carbsTargetG) },
      fat:     { value: Math.round(n.fatConsumedG),     goal: Math.round(n.fatTargetG) },
      mealsLogged: n.meals.length,
    };
  }

  private toSleepVm(latest: Sleep | null, week: Sleep[]): SleepVm {
    const bars = [0, 0, 0, 0, 0, 0, 0];
    for (const s of week) {
      const idx = mondayBasedWeekdayIndex(s.logDate);
      bars[idx] = s.sleepQuality;
    }

    const todayIdx = mondayBasedWeekdayIndex(todayIso());

    if (!latest) {
      return {
        durationLabel: '—',
        qualityScore: 0,
        qualityLabel: 'No data',
        bars,
        today: todayIdx,
      };
    }

    return {
      durationLabel: formatSleepDuration(latest.durationMinutes),
      qualityScore: latest.sleepQuality,
      qualityLabel: sleepQualityLabel(latest.sleepQuality),
      bars,
      today: todayIdx,
    };
  }

  private toActivityVm(r: RunSession): ActivityVm {
    const type = runTypeLabel(r.runType);
    const { icon, color } = this.activityVisuals(r.runType);
    return {
      type,
      icon,
      color,
      day: formatDayShort(r.dateTime),
      distance: formatDistance(r.distanceM),
      pace: formatPace(r.avgPaceSecondsPerKm),
    };
  }

  private activityVisuals(runType: string): { icon: string; color: ActivityVm['color'] } {
    switch (runType) {
      case 'LONG':     return { icon: 'ti-run',  color: 'cool' };
      case 'TEMPO':    return { icon: 'ti-bolt', color: 'accent' };
      case 'INTERVAL': return { icon: 'ti-bolt', color: 'accent' };
      case 'RACE':     return { icon: 'ti-bolt', color: 'accent' };
      case 'EASY':     return { icon: 'ti-walk', color: 'accent-soft' };
      case 'RECOVERY': return { icon: 'ti-walk', color: 'accent-soft' };
      default:         return { icon: 'ti-run',  color: 'accent' };
    }
  }

  readinessDash(): string {
    const r = this.readiness();
    if (!r) return `0 ${this.READINESS_CIRCUMFERENCE}`;
    const filled = (r.score / 100) * this.READINESS_CIRCUMFERENCE;
    return `${filled} ${this.READINESS_CIRCUMFERENCE}`;
  }

  nutritionDash(): string {
    const n = this.nutrition();
    if (!n || n.caloriesGoal === 0) return `0 ${this.NUTRITION_CIRCUMFERENCE}`;
    const ratio = Math.min(n.caloriesConsumed / n.caloriesGoal, 1);
    const filled = ratio * this.NUTRITION_CIRCUMFERENCE;
    return `${filled} ${this.NUTRITION_CIRCUMFERENCE}`;
  }

  pct(value: number, goal: number): number {
    if (!goal) return 0;
    return Math.min(Math.round((value / goal) * 100), 100);
  }

  activityBg(color: string): string {
    const map: Record<string, string> = {
      accent: 'rgba(255, 122, 26, 0.13)',
      'accent-soft': 'rgba(255, 154, 77, 0.13)',
      cool: 'rgba(123, 140, 255, 0.13)',
    };
    return map[color] ?? 'rgba(255, 255, 255, 0.06)';
  }

  activityText(color: string): string {
    const map: Record<string, string> = {
      accent: '#FF7A1A',
      'accent-soft': '#FF9A4D',
      cool: '#7B8CFF',
    };
    return map[color] ?? '#FFFFFF';
  }
}