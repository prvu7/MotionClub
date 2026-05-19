import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of } from 'rxjs';

import { RunService } from '../../services/run.service';
import { ReadinessService } from '../../services/readiness.service';
import { RunLogModal } from './run-log-modal/run-log-modal';
import { RunDetailModal } from './run-detail-modal/run-detail-modal';
import { TrainingCalendar } from './training-calendar/training-calendar';
import {
  ReadinessResponse,
  MISSING_COMPONENT_META,
} from '../../models/readiness.model';
import {
  RunSession,
  RunType,
  SessionStatus,
  RUN_TYPE_OPTIONS,
} from '../../models/run.model';

interface WeeklyVolumeBar {
  weekStartIso: string;
  label: string; 
  totalKm: number;
  heightPct: number; 
  isCurrent: boolean;
}

interface RunTypeSlice {
  type: RunType;
  label: string;
  count: number;
  percent: number;
  arcStart: number;
  arcEnd: number;
}

@Component({
  selector: 'app-training',
  imports: [CommonModule, RouterLink, RunLogModal, RunDetailModal, TrainingCalendar],
  templateUrl: './training.html',
  styleUrl: './training.scss',
})
export class Training implements OnInit {
  private readonly runService = inject(RunService);
  private readonly readinessService = inject(ReadinessService);

  protected readonly missingComponentMeta = MISSING_COMPONENT_META;
  protected readonly runTypeOptions = RUN_TYPE_OPTIONS;

  protected readonly loading = signal<boolean>(true);
  protected readonly readiness = signal<ReadinessResponse | null>(null);
  protected readonly readinessLoading = signal<boolean>(false);

  protected readonly todayPlanned = signal<RunSession | null>(null);
  protected readonly recentRuns = signal<RunSession[]>([]);

  protected readonly insightsRuns = signal<RunSession[]>([]);

  protected readonly viewedMonth = signal<Date>(firstOfMonth(new Date()));
  protected readonly monthRuns = signal<RunSession[]>([]);

  protected readonly logModalOpen = signal<boolean>(false);
  protected readonly detailModalRunId = signal<number | null>(null);
  protected readonly prefillRunForLog = signal<RunSession | null>(null);

  protected readonly todayLabel = computed(() => {
    const d = new Date();
    return d.toLocaleDateString(undefined, {
      weekday: 'long',
      month: 'long',
      day: 'numeric',
    });
  });

  protected readonly weeklyVolumeBars = computed<WeeklyVolumeBar[]>(() => {
    const runs = this.insightsRuns().filter(
      (r) => r.status === 'COMPLETED' || r.status === 'PARTIAL',
    );

    const today = startOfDay(new Date());
    const currentMonday = startOfWeek(today);
    const bars: WeeklyVolumeBar[] = [];

    for (let i = 7; i >= 0; i--) {
      const weekStart = addDays(currentMonday, -7 * i);
      const weekEnd = addDays(weekStart, 7);

      const totalMeters = runs
        .filter((r) => {
          const d = new Date(r.dateTime);
          return d >= weekStart && d < weekEnd;
        })
        .reduce((sum, r) => sum + (r.distanceM ?? 0), 0);

      const totalKm = totalMeters / 1000;
      bars.push({
        weekStartIso: toIso(weekStart),
        label: weekStart.toLocaleDateString(undefined, {
          month: 'short',
          day: 'numeric',
        }),
        totalKm: Math.round(totalKm * 10) / 10,
        heightPct: 0,
        isCurrent: i === 0,
      });
    }

    const maxKm = Math.max(1, ...bars.map((b) => b.totalKm));
    for (const b of bars) {
      b.heightPct = b.totalKm === 0 ? 0 : Math.min(100, (b.totalKm / maxKm) * 100);
    }

    return bars;
  });

  protected readonly runTypeSlices = computed<RunTypeSlice[]>(() => {
    const cutoff = addDays(startOfDay(new Date()), -30);
    const recent = this.insightsRuns().filter(
      (r) =>
        (r.status === 'COMPLETED' || r.status === 'PARTIAL') &&
        new Date(r.dateTime) >= cutoff,
    );

    const total = recent.length;
    if (total === 0) return [];

    const counts = new Map<RunType, number>();
    for (const run of recent) {
      counts.set(run.runType, (counts.get(run.runType) ?? 0) + 1);
    }

    const slices: RunTypeSlice[] = [];
    let cursor = 0;
    for (const opt of this.runTypeOptions) {
      const count = counts.get(opt.value) ?? 0;
      if (count === 0) continue;
      const fraction = count / total;
      slices.push({
        type: opt.value,
        label: opt.label,
        count,
        percent: Math.round(fraction * 100),
        arcStart: cursor,
        arcEnd: cursor + fraction,
      });
      cursor += fraction;
    }
    return slices;
  });

  protected readonly totalRunsLast30Days = computed(() =>
    this.runTypeSlices().reduce((s, x) => s + x.count, 0),
  );

  ngOnInit(): void {
    this.refreshAll();
  }

  protected refreshAll(): void {
    this.loading.set(true);
    this.readinessLoading.set(true);

    const today = toIso(new Date());
    const insightsStart = toIso(addDays(new Date(), -56));
    const { start: monthStart, end: monthEnd } = monthRange(this.viewedMonth());

    forkJoin({
      readiness: this.readinessService
        .calculate(today)
        .pipe(catchError(() => of<ReadinessResponse | null>(null))),
      todayPlanned: this.runService
        .getTodaysPlannedRun()
        .pipe(catchError(() => of<RunSession | null>(null))),
      recent: this.runService
        .getRecentCompleted(5)
        .pipe(catchError(() => of<RunSession[]>([]))),
      insights: this.runService
        .getInRange(insightsStart, today)
        .pipe(catchError(() => of<RunSession[]>([]))),
      monthRuns: this.runService
        .getInRange(monthStart, monthEnd)
        .pipe(catchError(() => of<RunSession[]>([]))),
    })
      .pipe(
        finalize(() => {
          this.loading.set(false);
          this.readinessLoading.set(false);
        }),
      )
      .subscribe(({ readiness, todayPlanned, recent, insights, monthRuns }) => {
        this.readiness.set(readiness);
        this.todayPlanned.set(todayPlanned ?? null);
        this.recentRuns.set(recent);
        this.insightsRuns.set(insights);
        this.monthRuns.set(monthRuns);
      });
  }

  protected refreshReadiness(): void {
    this.readinessLoading.set(true);
    const today = toIso(new Date());
    this.readinessService
      .calculate(today)
      .pipe(
        catchError(() => of<ReadinessResponse | null>(null)),
        finalize(() => this.readinessLoading.set(false)),
      )
      .subscribe((r) => this.readiness.set(r));
  }

  protected onMonthChange(newMonth: Date): void {
    this.viewedMonth.set(newMonth);
    const { start, end } = monthRange(newMonth);
    this.runService
      .getInRange(start, end)
      .pipe(catchError(() => of<RunSession[]>([])))
      .subscribe((runs) => this.monthRuns.set(runs));
  }

  protected onCalendarRunClick(runId: number): void {
    this.openDetailModal(runId);
  }

  protected onCalendarPlanClick(iso: string): void {
    const stub: RunSession = {
      id: 0,
      dateTime: `${iso}T09:00:00`,
      runType: 'EASY',
      status: 'PLANNED',
      distanceM: null,
      durationSeconds: null,
      avgPaceSecondsPerKm: null,
      bestPaceSecondsPerKm: null,
      elevationGainM: null,
      elevationLossM: null,
      avgHeartRate: null,
      maxHeartRate: null,
      avgCadenceSpm: null,
      caloriesBurned: null,
      rpe: null,
      routeName: null,
      weatherCondition: null,
      surfaceType: null,
      notes: null,
      intervals: null,
    };
    this.prefillRunForLog.set(stub);
    this.logModalOpen.set(true);
  }

  protected openLogModal(): void {
    this.prefillRunForLog.set(null);
    this.logModalOpen.set(true);
  }

  protected openLogModalToComplete(planned: RunSession): void {
    this.prefillRunForLog.set(planned);
    this.logModalOpen.set(true);
  }

  protected closeLogModal(): void {
    this.logModalOpen.set(false);
    this.prefillRunForLog.set(null);
  }

  protected onLogSaved(): void {
    this.closeLogModal();
    this.refreshAll();
  }

  protected openDetailModal(runId: number): void {
    this.detailModalRunId.set(runId);
  }

  protected closeDetailModal(): void {
    this.detailModalRunId.set(null);
  }

  protected onEditRequested(run: RunSession): void {
    this.detailModalRunId.set(null);
    this.prefillRunForLog.set(run);
    this.logModalOpen.set(true);
  }

  protected onRunUpdated(): void {
    this.closeDetailModal();
    this.refreshAll();
  }

  protected onRunDeleted(): void {
    this.closeDetailModal();
    this.refreshAll();
  }

  protected formatDistance(meters: number | null | undefined): string {
    if (!meters || meters <= 0) return '—';
    const km = meters / 1000;
    return km >= 10 ? `${km.toFixed(1)} km` : `${km.toFixed(2)} km`;
  }

  protected formatDuration(seconds: number | null | undefined): string {
    if (!seconds || seconds <= 0) return '—';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    if (h > 0) return `${h}h ${String(m).padStart(2, '0')}m`;
    return `${m}:${String(s).padStart(2, '0')}`;
  }

  protected formatPace(secondsPerKm: number | null | undefined): string {
    if (!secondsPerKm || secondsPerKm <= 0) return '—';
    const m = Math.floor(secondsPerKm / 60);
    const s = secondsPerKm % 60;
    return `${m}:${String(s).padStart(2, '0')} /km`;
  }

  protected formatDayShort(iso: string): string {
    const d = new Date(iso);
    return d.toLocaleDateString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
    });
  }

  protected runTypeLabel(type: RunType): string {
    return this.runTypeOptions.find((o) => o.value === type)?.label ?? type;
  }

  protected runTypeIcon(type: RunType): string {
    return this.runTypeOptions.find((o) => o.value === type)?.icon ?? 'run';
  }

  protected readinessTone(score: number): string {
    if (score >= 80) return 'text-emerald-400';
    if (score >= 60) return 'text-teal-400';
    if (score >= 40) return 'text-amber-400';
    if (score >= 20) return 'text-orange-400';
    return 'text-rose-400';
  }

  protected readinessRingStroke(score: number): string {
    if (score >= 80) return 'stroke-emerald-400';
    if (score >= 60) return 'stroke-teal-400';
    if (score >= 40) return 'stroke-amber-400';
    if (score >= 20) return 'stroke-orange-400';
    return 'stroke-rose-400';
  }

  protected readinessLabel(score: number): string {
    if (score >= 80) return 'Primed';
    if (score >= 60) return 'Good';
    if (score >= 40) return 'Fair';
    if (score >= 20) return 'Low';
    return 'Depleted';
  }

  protected arcPath(startFrac: number, endFrac: number, radius = 42, cx = 50, cy = 50): string {
    const start = polar(cx, cy, radius, startFrac);
    const end = polar(cx, cy, radius, endFrac);
    const largeArc = endFrac - startFrac > 0.5 ? 1 : 0;
    return `M ${start.x} ${start.y} A ${radius} ${radius} 0 ${largeArc} 1 ${end.x} ${end.y}`;
  }

  protected sliceColor(type: RunType): string {
    const map: Record<RunType, string> = {
      EASY: 'stroke-emerald-400',
      TEMPO: 'stroke-mc-accent',
      INTERVAL: 'stroke-rose-400',
      LONG_RUN: 'stroke-cyan-400',
      RACE: 'stroke-amber-400',
      RECOVERY_RUN: 'stroke-teal-400',
      TRAIL: 'stroke-violet-400',
    };
    return map[type];
  }

  protected sliceColorBg(type: RunType): string {
    const map: Record<RunType, string> = {
      EASY: 'bg-emerald-400',
      TEMPO: 'bg-mc-accent',
      INTERVAL: 'bg-rose-400',
      LONG_RUN: 'bg-cyan-400',
      RACE: 'bg-amber-400',
      RECOVERY_RUN: 'bg-teal-400',
      TRAIL: 'bg-violet-400',
    };
    return map[type];
  }

  protected statusDotClass(status: SessionStatus): string {
    switch (status) {
      case 'COMPLETED':
        return 'bg-emerald-400';
      case 'PLANNED':
        return 'bg-mc-accent';
      case 'PARTIAL':
        return 'bg-amber-400';
      case 'SKIPPED':
        return 'bg-mc-text-faint';
    }
  }
}

function toIso(d: Date): string {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function startOfDay(d: Date): Date {
  const out = new Date(d);
  out.setHours(0, 0, 0, 0);
  return out;
}

function startOfWeek(d: Date): Date {
  // Week starts Monday.
  const out = startOfDay(d);
  const day = out.getDay();
  const diff = day === 0 ? -6 : 1 - day;
  out.setDate(out.getDate() + diff);
  return out;
}

function addDays(d: Date, days: number): Date {
  const out = new Date(d);
  out.setDate(out.getDate() + days);
  return out;
}

function firstOfMonth(d: Date): Date {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}

function monthRange(month: Date): { start: string; end: string } {
  const start = new Date(month.getFullYear(), month.getMonth(), 1);
  const end = new Date(month.getFullYear(), month.getMonth() + 1, 0);
  return { start: toIso(start), end: toIso(end) };
}

function polar(cx: number, cy: number, r: number, frac: number): { x: number; y: number } {
  const angle = frac * 2 * Math.PI - Math.PI / 2;
  return { x: cx + r * Math.cos(angle), y: cy + r * Math.sin(angle) };
}