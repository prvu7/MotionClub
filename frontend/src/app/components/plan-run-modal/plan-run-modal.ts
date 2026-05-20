import { Component, EventEmitter, Input, OnInit, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';
import {
  PlannedRun,
  PlannedRunRequest,
  RUN_TYPES,
  RUN_TYPE_LABELS,
  RunType,
} from '../../models/planned-run.model';
import { PlannedRunService } from '../../services/planned-run.service';

interface WindowDay {
  date: string;
  dayLabel: string;
  dateLabel: string;
  isToday: boolean;
}

interface FormState {
  runType: RunType;
  plannedDate: string;
  distanceKm: number | null;
  notes: string;
}

@Component({
  selector: 'app-plan-run-modal',
  imports: [CommonModule, FormsModule],
  templateUrl: './plan-run-modal.html',
})
export class PlanRunModal implements OnInit {
  private readonly plannedRunService = inject(PlannedRunService);

  @Input({ required: true }) mode!: 'create' | 'edit';
  @Input() existingRun: PlannedRun | null = null;
  @Input() prefillDate: string | null = null;

  @Output() closed = new EventEmitter<void>();
  @Output() saved = new EventEmitter<void>();

  protected readonly runTypes = RUN_TYPES;
  protected readonly runTypeLabels = RUN_TYPE_LABELS;

  protected readonly form = signal<FormState>({
    runType: 'EASY',
    plannedDate: this.toIso(new Date()),
    distanceKm: null,
    notes: '',
  });

  protected readonly saving = signal<boolean>(false);
  protected readonly deleting = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly windowDays = computed<WindowDay[]>(() => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const todayIso = this.toIso(today);

    const days: WindowDay[] = [];
    for (let i = 0; i < 7; i++) {
      const d = new Date(today);
      d.setDate(d.getDate() + i);
      const iso = this.toIso(d);
      days.push({
        date: iso,
        dayLabel: d.toLocaleDateString(undefined, { weekday: 'short' }),
        dateLabel: String(d.getDate()),
        isToday: iso === todayIso,
      });
    }
    return days;
  });

  ngOnInit(): void {
    if (this.mode === 'edit' && this.existingRun) {
      const r = this.existingRun;
      this.form.set({
        runType: r.runType,
        plannedDate: r.plannedDate,
        distanceKm: r.targetDistanceM === null ? null : Math.round(r.targetDistanceM / 10) / 100,
        notes: r.notes ?? '',
      });
    } else if (this.mode === 'create') {
      const prefill = this.prefillDate ?? this.toIso(new Date());
      this.form.set({
        runType: 'EASY',
        plannedDate: prefill,
        distanceKm: null,
        notes: '',
      });
    }
  }

  protected onBackdropClick(): void {
    if (this.saving() || this.deleting()) return;
    this.closed.emit();
  }

  protected onCloseClick(): void {
    if (this.saving() || this.deleting()) return;
    this.closed.emit();
  }

  protected patchForm<K extends keyof FormState>(key: K, value: FormState[K]): void {
    this.form.set({ ...this.form(), [key]: value });
  }

  protected pickDate(iso: string): void {
    this.patchForm('plannedDate', iso);
  }

  protected pickRunType(type: RunType): void {
    this.patchForm('runType', type);
  }

  protected save(): void {
    const f = this.form();
    const err = this.validate(f);
    if (err) { this.formError.set(err); return; }

    const request: PlannedRunRequest = {
      runType: f.runType,
      plannedDate: f.plannedDate,
      targetDistanceM: f.distanceKm === null ? null : Math.round(f.distanceKm * 1000),
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);

    const call$ = this.mode === 'edit' && this.existingRun
      ? this.plannedRunService.update(this.existingRun.id, request)
      : this.plannedRunService.create(request);

    call$.pipe(
      catchError(e => {
        this.formError.set(this.extractError(e, 'Could not save planned run.'));
        return of(null);
      }),
      finalize(() => this.saving.set(false)),
    ).subscribe(result => {
      if (result) this.saved.emit();
    });
  }

  protected delete(): void {
    if (this.mode !== 'edit' || !this.existingRun) return;
    if (!window.confirm('Delete this planned run?')) return;

    this.deleting.set(true);
    this.formError.set(null);

    this.plannedRunService.delete(this.existingRun.id)
      .pipe(finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => this.saved.emit(),
        error: (e) => this.formError.set(this.extractError(e, 'Could not delete planned run.')),
      });
  }

  private validate(f: FormState): string | null {
    if (!f.runType) return 'Run type is required.';
    if (!f.plannedDate) return 'Planned date is required.';
    if (f.distanceKm !== null) {
      if (f.distanceKm < 0) return 'Distance cannot be negative.';
      if (f.distanceKm > 100) return 'Distance must be at most 100 km.';
    }
    if (f.notes.length > 500) return 'Notes must be at most 500 characters.';
    return null;
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}