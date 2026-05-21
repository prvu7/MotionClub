import { Component, EventEmitter, Input, OnInit, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';
import { CompletedRun, CompletedRunUpdateRequest } from '../../models/completed-run.model';
import { CompletedRunService } from '../../services/completed-run.service';
import { RUN_TYPES, RUN_TYPE_LABELS, RunType } from '../../models/planned-run.model';
import { parseUtcDate } from '../../utils/date-utils';
import { RoutePreview } from '../route-preview/route-preview';

interface EditState {
  runType: RunType | null;
  rpe: number | null;
  notes: string;
}

@Component({
  selector: 'app-activity-detail-modal',
  imports: [CommonModule, FormsModule, RoutePreview],
  templateUrl: './activity-detail-modal.html',
})
export class ActivityDetailModal implements OnInit {
  private readonly completedRunService = inject(CompletedRunService);

  @Input({ required: true }) runId!: number;

  @Output() closed = new EventEmitter<void>();
  @Output() updated = new EventEmitter<void>();
  @Output() deleted = new EventEmitter<void>();

  protected readonly runTypes = RUN_TYPES;
  protected readonly runTypeLabels = RUN_TYPE_LABELS;

  protected readonly run = signal<CompletedRun | null>(null);
  protected readonly loading = signal<boolean>(true);
  protected readonly loadError = signal<string | null>(null);

  protected readonly edit = signal<EditState>({
    runType: null,
    rpe: null,
    notes: '',
  });

  protected readonly saving = signal<boolean>(false);
  protected readonly deleting = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly isDirty = computed(() => {
    const r = this.run();
    if (!r) return false;
    const e = this.edit();
    return e.runType !== r.runType
        || e.rpe !== r.rpe
        || (e.notes || null) !== (r.notes || null);
  });

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.loadError.set(null);
    this.completedRunService.getById(this.runId)
      .pipe(
        catchError(e => {
          this.loadError.set(this.extractError(e, 'Could not load run details.'));
          return of(null);
        }),
        finalize(() => this.loading.set(false)),
      )
      .subscribe(r => {
        if (!r) return;
        this.run.set(r);
        this.edit.set({
          runType: r.runType,
          rpe: r.rpe,
          notes: r.notes ?? '',
        });
      });
  }

  protected onBackdropClick(): void {
    if (this.saving() || this.deleting()) return;
    this.closed.emit();
  }

  protected onCloseClick(): void {
    if (this.saving() || this.deleting()) return;
    this.closed.emit();
  }

  protected pickRunType(type: RunType | null): void {
    this.edit.set({ ...this.edit(), runType: type });
  }

  protected setRpe(value: number | null): void {
    this.edit.set({ ...this.edit(), rpe: value });
  }

  protected setNotes(value: string): void {
    this.edit.set({ ...this.edit(), notes: value });
  }

  protected saveChanges(): void {
    const e = this.edit();
    if (e.rpe !== null && (e.rpe < 1 || e.rpe > 10)) {
      this.formError.set('RPE must be between 1 and 10.');
      return;
    }
    if (e.notes.length > 500) {
      this.formError.set('Notes must be at most 500 characters.');
      return;
    }

    const request: CompletedRunUpdateRequest = {
      runType: e.runType,
      rpe: e.rpe,
      notes: e.notes.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);
    this.completedRunService.update(this.runId, request)
      .pipe(
        catchError(err => {
          this.formError.set(this.extractError(err, 'Could not save changes.'));
          return of(null);
        }),
        finalize(() => this.saving.set(false)),
      )
      .subscribe(result => {
        if (result) this.updated.emit();
      });
  }

  protected deleteRun(): void {
    if (!window.confirm('Delete this run from MotionClub? Your Strava activity is not affected.')) return;
    this.deleting.set(true);
    this.formError.set(null);
    this.completedRunService.delete(this.runId)
      .pipe(finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => this.deleted.emit(),
        error: (err) => this.formError.set(this.extractError(err, 'Could not delete run.')),
      });
  }

  protected formatDateTime(iso: string): string {
    const d = parseUtcDate(iso);
    return d.toLocaleString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
  }

  protected formatDistance(meters: number): string {
    const km = meters / 1000;
    return km >= 10 ? `${km.toFixed(1)}` : `${km.toFixed(2)}`;
  }

  protected formatDuration(seconds: number): string {
    if (!seconds || seconds <= 0) return '—';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    if (h > 0) return `${h}h ${String(m).padStart(2, '0')}m ${String(s).padStart(2, '0')}s`;
    return `${m}m ${String(s).padStart(2, '0')}s`;
  }

  protected formatPace(secondsPerKm: number | null): string {
    if (!secondsPerKm || secondsPerKm <= 0) return '—';
    const m = Math.floor(secondsPerKm / 60);
    const s = secondsPerKm % 60;
    return `${m}:${String(s).padStart(2, '0')}`;
  }

  protected elevationLine(): string | null {
    const r = this.run();
    if (!r) return null;
    const gain = r.elevationGainMeters;
    const high = r.elevHighMeters;
    const low = r.elevLowMeters;
    const hasGain = gain !== null && gain > 0;
    const hasRange = high !== null && low !== null;
    if (!hasGain && !hasRange) return null;
    if (hasGain && hasRange) return `+${gain}m  ·  ${low}–${high}m`;
    if (hasGain) return `+${gain}m`;
    return `${low}–${high}m`;
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}