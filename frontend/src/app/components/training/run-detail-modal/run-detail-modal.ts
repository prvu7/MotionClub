import { Component, EventEmitter, Input, OnInit, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, of } from 'rxjs';

import { RunService } from '../../../services/run.service';
import {
  RunSession,
  RunType,
  SessionStatus,
  RUN_TYPE_OPTIONS,
  SESSION_STATUS_OPTIONS,
  SURFACE_TYPE_OPTIONS,
  WEATHER_OPTIONS,
} from '../../../models/run.model';

@Component({
  selector: 'app-run-detail-modal',
  imports: [CommonModule],
  templateUrl: './run-detail-modal.html',
})
export class RunDetailModal implements OnInit {
  @Input({ required: true }) runId!: number;

  @Output() editRequested = new EventEmitter<RunSession>();
  @Output() deleted = new EventEmitter<void>();
  @Output() closed = new EventEmitter<void>();

  private readonly runService = inject(RunService);

  protected readonly runTypeOptions = RUN_TYPE_OPTIONS;
  protected readonly statusOptions = SESSION_STATUS_OPTIONS;
  protected readonly surfaceOptions = SURFACE_TYPE_OPTIONS;
  protected readonly weatherOptions = WEATHER_OPTIONS;

  protected readonly loading = signal<boolean>(true);
  protected readonly error = signal<string | null>(null);
  protected readonly run = signal<RunSession | null>(null);
  protected readonly deleting = signal<boolean>(false);

  protected readonly hasIntervals = computed(() => {
    const r = this.run();
    return !!r && Array.isArray(r.intervals) && r.intervals.length > 0;
  });

  ngOnInit(): void {
    this.runService.getById(this.runId)
      .pipe(
        catchError((e) => {
          this.error.set(this.extractError(e, 'Could not load this run.'));
          return of(null);
        }),
        finalize(() => this.loading.set(false)),
      )
      .subscribe((r) => this.run.set(r));
  }

  protected requestEdit(): void {
    const r = this.run();
    if (!r) return;
    this.editRequested.emit(r);
  }

  protected requestDelete(): void {
    const r = this.run();
    if (!r) return;
    if (!window.confirm('Delete this run? This cannot be undone.')) return;

    this.deleting.set(true);
    this.runService.delete(r.id)
      .pipe(
        catchError((e) => {
          this.error.set(this.extractError(e, 'Could not delete run.'));
          return of(null);
        }),
        finalize(() => this.deleting.set(false)),
      )
      .subscribe((result) => {
        if (result === null && this.error()) return;
        this.deleted.emit();
      });
  }

  protected close(): void {
    this.closed.emit();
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
    if (h > 0) return `${h}h ${String(m).padStart(2, '0')}m ${String(s).padStart(2, '0')}s`;
    return `${m}:${String(s).padStart(2, '0')}`;
  }

  protected formatPace(secondsPerKm: number | null | undefined): string {
    if (!secondsPerKm || secondsPerKm <= 0) return '—';
    const m = Math.floor(secondsPerKm / 60);
    const s = secondsPerKm % 60;
    return `${m}:${String(s).padStart(2, '0')} /km`;
  }

  protected formatDateTime(iso: string): string {
    const d = new Date(iso);
    return d.toLocaleString(undefined, {
      weekday: 'long',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  protected formatRest(seconds: number | null | undefined): string {
    if (!seconds || seconds <= 0) return '—';
    if (seconds < 60) return `${seconds}s`;
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return s === 0 ? `${m}m` : `${m}m ${s}s`;
  }

  protected runTypeLabel(type: RunType): string {
    return this.runTypeOptions.find((o) => o.value === type)?.label ?? type;
  }

  protected runTypeIcon(type: RunType): string {
    return this.runTypeOptions.find((o) => o.value === type)?.icon ?? 'run';
  }

  protected statusLabel(status: SessionStatus): string {
    return this.statusOptions.find((o) => o.value === status)?.label ?? status;
  }

  protected surfaceLabel(value: string | null): string {
    if (!value) return '—';
    return this.surfaceOptions.find((o) => o.value === value)?.label ?? value;
  }

  protected weatherLabel(value: string | null): string {
    if (!value) return '—';
    return this.weatherOptions.find((o) => o.value === value)?.label ?? value;
  }

  protected weatherIcon(value: string | null): string {
    if (!value) return 'circle-dashed';
    return this.weatherOptions.find((o) => o.value === value)?.icon ?? 'circle-dashed';
  }

  protected statusBadgeClasses(status: SessionStatus): string {
    switch (status) {
      case 'COMPLETED':
        return 'bg-emerald-500/10 text-emerald-400 ring-emerald-500/30';
      case 'PLANNED':
        return 'bg-mc-accent/10 text-mc-accent ring-mc-accent/30';
      case 'PARTIAL':
        return 'bg-amber-500/10 text-amber-400 ring-amber-500/30';
      case 'SKIPPED':
        return 'bg-mc-text-faint/10 text-mc-text-faint ring-mc-border';
    }
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}