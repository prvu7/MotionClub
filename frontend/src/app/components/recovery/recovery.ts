import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';
import { RecoveryService } from '../../services/recovery';
import { Recovery, RecoveryRequest } from '../../models/recovery.model';
import { DatePicker } from '../date-picker/date-picker';

interface RecoveryFormState {
  sorenessLevel: number;
  fatigueLevel: number;
  stressLevel: number;
  hydrationLevel: number;
  recoveryMethod: string;
  notes: string;
}

@Component({
  selector: 'app-recovery',
  imports: [CommonModule, FormsModule, DatePicker],
  templateUrl: './recovery.html'
})
export class RecoveryPage {
  private readonly recoveryService = inject(RecoveryService);

  protected readonly today = this.toIso(new Date());
  protected readonly selectedDate = signal<string>(this.today);

  protected readonly dayLog = signal<Recovery | null>(null);
  protected readonly loading = signal<boolean>(true);

  protected readonly logFormOpen = signal<boolean>(false);
  protected readonly editingLog = signal<Recovery | null>(null);
  protected readonly saving = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = signal<RecoveryFormState>(this.emptyForm());

  protected readonly selectedDateLabel = computed(() => {
    const iso = this.selectedDate();
    if (iso === this.today) return 'Today';
    const yesterday = this.toIso(this.addDays(new Date(), -1));
    if (iso === yesterday) return 'Yesterday';
    return this.formatDateLong(iso);
  });

  protected readonly overallScore = computed(() => {
    const log = this.dayLog();
    if (!log) return 0;
    return this.calculateScore(log.sorenessLevel, log.fatigueLevel, log.stressLevel, log.hydrationLevel);
  });

  ngOnInit(): void {
    this.refreshDay();
  }

  protected onDateChange(value: string): void {
    if (!value) return;
    if (value > this.today) value = this.today;
    this.selectedDate.set(value);
    this.logFormOpen.set(false);
    this.refreshDay();
  }

  protected openLogForm(): void {
    this.form.set(this.emptyForm());
    this.formError.set(null);
    this.logFormOpen.set(true);
  }

  protected cancelLogForm(): void {
    this.logFormOpen.set(false);
    this.formError.set(null);
  }

  protected saveLog(): void {
    const f = this.form();
    const request: RecoveryRequest = {
      date: this.selectedDate(),
      sorenessLevel: f.sorenessLevel,
      fatigueLevel: f.fatigueLevel,
      stressLevel: f.stressLevel,
      hydrationLevel: f.hydrationLevel,
      recoveryMethod: f.recoveryMethod.trim() || null,
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.recoveryService.create(request)
      .pipe(
        catchError(e => {
          this.formError.set('Could not save recovery log.');
          return of(null);
        }),
        finalize(() => this.saving.set(false))
      )
      .subscribe(result => {
        if (!result) return;
        this.logFormOpen.set(false);
        this.refreshDay();
      });
  }

  protected openEditModal(): void {
    const log = this.dayLog();
    if (!log) return;
    this.form.set({
      sorenessLevel: log.sorenessLevel,
      fatigueLevel: log.fatigueLevel,
      stressLevel: log.stressLevel,
      hydrationLevel: log.hydrationLevel,
      recoveryMethod: log.recoveryMethod ?? '',
      notes: log.notes ?? '',
    });
    this.editingLog.set(log);
  }

  protected cancelEdit(): void {
    this.editingLog.set(null);
  }

  protected saveEdit(): void {
    const log = this.editingLog();
    if (!log) return;
    const f = this.form();

    const request: RecoveryRequest = {
      date: log.date,
      sorenessLevel: f.sorenessLevel,
      fatigueLevel: f.fatigueLevel,
      stressLevel: f.stressLevel,
      hydrationLevel: f.hydrationLevel,
      recoveryMethod: f.recoveryMethod.trim() || null,
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.recoveryService.update(log.id, request)
      .pipe(
        catchError(e => {
          this.formError.set('Could not update recovery log.');
          return of(null);
        }),
        finalize(() => this.saving.set(false))
      )
      .subscribe(result => {
        if (!result) return;
        this.editingLog.set(null);
        this.refreshDay();
      });
  }

  protected deleteLog(): void {
    const log = this.dayLog();
    if (!log) return;
    if (!window.confirm('Delete this recovery log?')) return;

    this.recoveryService.delete(log.id)
      .pipe(catchError(() => of(null)))
      .subscribe(() => this.refreshDay());
  }

  protected patchForm<K extends keyof RecoveryFormState>(key: K, value: RecoveryFormState[K]): void {
    this.form.set({ ...this.form(), [key]: value });
  }

  protected calculateScore(soreness: number, fatigue: number, stress: number, hydration: number): number {
    // Invert bad metrics so 10 is good for math purposes: (11 - metric)
    const invSoreness = 11 - soreness;
    const invFatigue = 11 - fatigue;
    const invStress = 11 - stress;
    
    // Max possible points is 40. 
    const total = invSoreness + invFatigue + invStress + hydration;
    return Math.round((total / 40) * 100);
  }

  protected scoreTint(score: number): string {
    if (score >= 80) return 'text-emerald-500';
    if (score >= 60) return 'text-amber-500';
    return 'text-rose-500';
  }

  private refreshDay(): void {
    this.loading.set(true);
    this.recoveryService.getByDate(this.selectedDate())
      .pipe(
        catchError(() => of(null)),
        finalize(() => this.loading.set(false))
      )
      .subscribe(log => this.dayLog.set(log));
  }

  private emptyForm(): RecoveryFormState {
    return {
      sorenessLevel: 1,
      fatigueLevel: 1,
      stressLevel: 1,
      hydrationLevel: 5,
      recoveryMethod: '',
      notes: '',
    };
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private parseIso(iso: string): Date {
    const [y, m, d] = iso.split('-').map(Number);
    return new Date(y, m - 1, d);
  }

  private addDays(d: Date, days: number): Date {
    const out = new Date(d);
    out.setDate(out.getDate() + days);
    return out;
  }

  private formatDateLong(iso: string): string {
    const d = this.parseIso(iso);
    return d.toLocaleDateString(undefined, { month: 'long', day: 'numeric' });
  }
}