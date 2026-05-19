import { Component, EventEmitter, Input, Output, computed, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';

import { RunService } from '../../../services/run.service';
import {
  RunSession,
  RunSessionRequest,
  RunIntervalRequest,
  RunType,
  SessionStatus,
  SurfaceType,
  WeatherCondition,
  RUN_TYPE_OPTIONS,
  SESSION_STATUS_OPTIONS,
  SURFACE_TYPE_OPTIONS,
  WEATHER_OPTIONS,
} from '../../../models/run.model';

interface IntervalFormRow {
  repeatNumber: number | null;
  distanceM: number | null;
  durationSeconds: number | null;
  paceMin: number | null;
  paceSec: number | null;
  avgHeartRate: number | null;
  restSeconds: number | null;
  notes: string;
}

interface RunFormState {
  // Basics
  dateTime: string;
  runType: RunType;
  status: SessionStatus;
  distanceKm: number | null;
  durationMinutes: number | null;
  durationSeconds: number | null;

  avgPaceMin: number | null;
  avgPaceSec: number | null;
  bestPaceMin: number | null;
  bestPaceSec: number | null;
  avgHeartRate: number | null;
  maxHeartRate: number | null;
  avgCadenceSpm: number | null;
  caloriesBurned: number | null;
  elevationGainM: number | null;
  elevationLossM: number | null;

  routeName: string;
  weatherCondition: WeatherCondition | null;
  surfaceType: SurfaceType | null;
  rpe: number | null;
  notes: string;

  intervals: IntervalFormRow[];
}

@Component({
  selector: 'app-run-log-modal',
  imports: [CommonModule, FormsModule],
  templateUrl: './run-log-modal.html',
})
export class RunLogModal implements OnInit {
  @Input() prefill: RunSession | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() closed = new EventEmitter<void>();

  private readonly runService = inject(RunService);

  protected readonly runTypeOptions = RUN_TYPE_OPTIONS;
  protected readonly statusOptions = SESSION_STATUS_OPTIONS;
  protected readonly surfaceOptions = SURFACE_TYPE_OPTIONS;
  protected readonly weatherOptions = WEATHER_OPTIONS;

  protected readonly saving = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = signal<RunFormState>(this.emptyForm());

  protected readonly isPlanned = computed(() => this.form().status === 'PLANNED');

  protected readonly showIntervalsSection = computed(
    () => this.form().runType === 'INTERVAL' || this.form().runType === 'TEMPO',
  );

  private isEditingExisting(): boolean {
    return this.prefill != null && this.prefill.id > 0;
  }

  protected readonly modalTitle = computed(() => {
    const p = this.prefill;
    if (p && p.id > 0) return 'Complete planned run';
    return this.isPlanned() ? 'Plan a run' : 'Log a run';
  });

  ngOnInit(): void {
    if (this.prefill) {
      const statusOverride = this.isEditingExisting() ? 'COMPLETED' : undefined;
      this.form.set(this.formFromRun(this.prefill, statusOverride));
    }
  }

  protected patchForm<K extends keyof RunFormState>(key: K, value: RunFormState[K]): void {
    this.form.set({ ...this.form(), [key]: value });
  }

  protected setStatus(status: SessionStatus): void {
    this.patchForm('status', status);
  }

  protected setRunType(runType: RunType): void {
    this.patchForm('runType', runType);
  }

  protected addInterval(): void {
    const existing = this.form().intervals;
    this.patchForm('intervals', [
      ...existing,
      {
        repeatNumber: existing.length + 1,
        distanceM: null,
        durationSeconds: null,
        paceMin: null,
        paceSec: null,
        avgHeartRate: null,
        restSeconds: null,
        notes: '',
      },
    ]);
  }

  protected removeInterval(index: number): void {
    const next = this.form().intervals.filter((_, i) => i !== index);
    for (let i = 0; i < next.length; i++) next[i].repeatNumber = i + 1;
    this.patchForm('intervals', next);
  }

  protected patchInterval<K extends keyof IntervalFormRow>(
    index: number,
    key: K,
    value: IntervalFormRow[K],
  ): void {
    const next = this.form().intervals.map((row, i) =>
      i === index ? { ...row, [key]: value } : row,
    );
    this.patchForm('intervals', next);
  }

  protected save(): void {
    const f = this.form();
    const err = this.validate(f);
    if (err) {
      this.formError.set(err);
      return;
    }
    this.formError.set(null);

    const request = this.buildRequest(f);

    this.saving.set(true);
    const isUpdate = this.prefill != null && this.prefill.id > 0;
    const op$ = isUpdate
      ? this.runService.update(this.prefill!.id, request)
      : this.runService.create(request);

    op$
      .pipe(
        catchError((e) => {
          this.formError.set(this.extractError(e, 'Could not save run.'));
          return of(null);
        }),
        finalize(() => this.saving.set(false)),
      )
      .subscribe((result) => {
        if (!result) return;
        this.saved.emit();
      });
  }

  protected close(): void {
    this.closed.emit();
  }

  private emptyForm(): RunFormState {
    return {
      dateTime: this.toDatetimeLocal(new Date()),
      runType: 'EASY',
      status: 'COMPLETED',
      distanceKm: null,
      durationMinutes: null,
      durationSeconds: null,

      avgPaceMin: null,
      avgPaceSec: null,
      bestPaceMin: null,
      bestPaceSec: null,
      avgHeartRate: null,
      maxHeartRate: null,
      avgCadenceSpm: null,
      caloriesBurned: null,
      elevationGainM: null,
      elevationLossM: null,

      routeName: '',
      weatherCondition: null,
      surfaceType: null,
      rpe: null,
      notes: '',

      intervals: [],
    };
  }

  private formFromRun(run: RunSession, statusOverride?: SessionStatus): RunFormState {
    const [avgPaceMin, avgPaceSec] = secondsToMinSec(run.avgPaceSecondsPerKm);
    const [bestPaceMin, bestPaceSec] = secondsToMinSec(run.bestPaceSecondsPerKm);
    const [durationMinutes, durationSeconds] = totalSecondsToMinSec(run.durationSeconds);

    return {
      dateTime: this.toDatetimeLocal(new Date(run.dateTime)),
      runType: run.runType,
      status: statusOverride ?? run.status,
      distanceKm: run.distanceM != null ? run.distanceM / 1000 : null,
      durationMinutes,
      durationSeconds,

      avgPaceMin,
      avgPaceSec,
      bestPaceMin,
      bestPaceSec,
      avgHeartRate: run.avgHeartRate,
      maxHeartRate: run.maxHeartRate,
      avgCadenceSpm: run.avgCadenceSpm,
      caloriesBurned: run.caloriesBurned,
      elevationGainM: run.elevationGainM,
      elevationLossM: run.elevationLossM,

      routeName: run.routeName ?? '',
      weatherCondition: run.weatherCondition,
      surfaceType: run.surfaceType,
      rpe: run.rpe,
      notes: run.notes ?? '',

      intervals: (run.intervals ?? []).map((iv) => {
        const [paceMin, paceSec] = secondsToMinSec(iv.paceSecondsPerKm);
        return {
          repeatNumber: iv.repeatNumber,
          distanceM: iv.distanceM,
          durationSeconds: iv.durationSeconds,
          paceMin,
          paceSec,
          avgHeartRate: iv.avgHeartRate,
          restSeconds: iv.restSeconds,
          notes: iv.notes ?? '',
        };
      }),
    };
  }

  private buildRequest(f: RunFormState): RunSessionRequest {
    const distanceM = f.distanceKm != null ? Math.round(f.distanceKm * 1000) : null;
    const durationSeconds = combineMinSecToSeconds(f.durationMinutes, f.durationSeconds);
    const avgPaceSecondsPerKm = combineMinSecToSeconds(f.avgPaceMin, f.avgPaceSec);
    const bestPaceSecondsPerKm = combineMinSecToSeconds(f.bestPaceMin, f.bestPaceSec);

    const intervals: RunIntervalRequest[] = f.intervals.map((row) => ({
      repeatNumber: row.repeatNumber,
      distanceM: row.distanceM,
      durationSeconds: row.durationSeconds,
      paceSecondsPerKm: combineMinSecToSeconds(row.paceMin, row.paceSec),
      avgHeartRate: row.avgHeartRate,
      restSeconds: row.restSeconds,
      notes: nullIfBlank(row.notes),
    }));

    return {
      dateTime: this.toLocalDateTimeString(f.dateTime),
      runType: f.runType,
      status: f.status,
      distanceM,
      durationSeconds,
      avgPaceSecondsPerKm,
      bestPaceSecondsPerKm,
      elevationGainM: f.elevationGainM,
      elevationLossM: f.elevationLossM,
      avgHeartRate: f.avgHeartRate,
      maxHeartRate: f.maxHeartRate,
      avgCadenceSpm: f.avgCadenceSpm,
      caloriesBurned: f.caloriesBurned,
      rpe: f.rpe,
      routeName: nullIfBlank(f.routeName),
      weatherCondition: f.weatherCondition,
      surfaceType: f.surfaceType,
      notes: nullIfBlank(f.notes),
      intervals: intervals.length > 0 ? intervals : null,
    };
  }

  private validate(f: RunFormState): string | null {
    if (!f.dateTime) return 'Date and time are required.';
    if (!f.runType) return 'Run type is required.';
    if (!f.status) return 'Status is required.';

    if (f.distanceKm != null && f.distanceKm < 0) return 'Distance must be positive.';
    if (f.distanceKm != null && f.distanceKm > 500) return 'Distance over 500 km — please check.';

    if (
      (f.durationMinutes != null && f.durationMinutes < 0) ||
      (f.durationSeconds != null && f.durationSeconds < 0)
    )
      return 'Duration must be positive.';

    if (f.rpe != null && (f.rpe < 1 || f.rpe > 10)) return 'RPE must be between 1 and 10.';
    if (f.avgHeartRate != null && (f.avgHeartRate < 30 || f.avgHeartRate > 250))
      return 'Average heart rate looks off (30–250 bpm).';
    if (f.maxHeartRate != null && (f.maxHeartRate < 30 || f.maxHeartRate > 250))
      return 'Max heart rate looks off (30–250 bpm).';

    for (let i = 0; i < f.intervals.length; i++) {
      const iv = f.intervals[i];
      if (iv.distanceM != null && iv.distanceM < 0)
        return `Interval ${i + 1}: distance must be positive.`;
      if (iv.durationSeconds != null && iv.durationSeconds < 0)
        return `Interval ${i + 1}: duration must be positive.`;
    }

    if (f.status === 'COMPLETED' && f.distanceKm == null && f.durationMinutes == null) {
      return 'Completed runs need at least a distance or duration.';
    }

    return null;
  }

  private toDatetimeLocal(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hh = String(d.getHours()).padStart(2, '0');
    const mm = String(d.getMinutes()).padStart(2, '0');
    return `${y}-${m}-${day}T${hh}:${mm}`;
  }

  private toLocalDateTimeString(value: string): string {
    return value.length === 16 ? `${value}:00` : value;
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}

function secondsToMinSec(total: number | null): [number | null, number | null] {
  if (total == null || total <= 0) return [null, null];
  return [Math.floor(total / 60), total % 60];
}

function totalSecondsToMinSec(total: number | null): [number | null, number | null] {
  if (total == null || total <= 0) return [null, null];
  return [Math.floor(total / 60), total % 60];
}

function combineMinSecToSeconds(min: number | null, sec: number | null): number | null {
  const m = min ?? 0;
  const s = sec ?? 0;
  if (m === 0 && s === 0) return null;
  return m * 60 + s;
}

function nullIfBlank(s: string | null | undefined): string | null {
  if (s == null) return null;
  const trimmed = s.trim();
  return trimmed.length === 0 ? null : trimmed;
}