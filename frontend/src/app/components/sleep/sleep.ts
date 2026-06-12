import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { SleepService } from '../../services/sleep.service';
import { Sleep, SleepRequest } from '../../models/sleep.model';
import { DatePicker } from '../date-picker/date-picker';

interface SleepFormState {
  bedtime: string;
  waketime: string;
  quality: number;
  notes: string;
}

interface WeekStats {
  avgDurationMin: number;
  avgQuality: number;
  avgBedtimeMinutes: number | null;
  nightsLogged: number;
}

interface WeekBar {
  date: string;
  dayLabel: string;
  durationMin: number;
  quality: number;
  heightPct: number;
  isSelected: boolean;
  isToday: boolean;
}

@Component({
  selector: 'app-sleep',
  imports: [CommonModule, FormsModule, DatePicker],
  templateUrl: './sleep.html',
  styleUrl: './sleep.scss',
})
export class SleepPage implements OnInit {
  private readonly sleepService = inject(SleepService);

  protected readonly today = this.toIso(new Date());
  protected readonly selectedDate = signal<string>(this.today);

  protected readonly dayLog = signal<Sleep | null>(null);
  protected readonly weekLogs = signal<Sleep[]>([]);
  protected readonly loading = signal<boolean>(true);
  protected readonly error = signal<boolean>(false);

  protected readonly logFormOpen = signal<boolean>(false);
  protected readonly editingLog = signal<Sleep | null>(null); 
  protected readonly saving = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = signal<SleepFormState>(this.emptyForm(this.today));

  protected readonly selectedDateLabel = computed(() => {
    const iso = this.selectedDate();
    if (iso === this.today) return 'Today';
    const yesterday = this.toIso(this.addDays(new Date(), -1));
    if (iso === yesterday) return 'Yesterday';
    return this.formatDateLong(iso);
  });

  protected readonly weekStats = computed<WeekStats>(() => {
    const logs = this.weekLogs();
    if (logs.length === 0) {
      return { avgDurationMin: 0, avgQuality: 0, avgBedtimeMinutes: null, nightsLogged: 0 };
    }

    const totalDuration = logs.reduce((s, l) => s + l.durationMinutes, 0);
    const totalQuality = logs.reduce((s, l) => s + l.sleepQuality, 0);

    const ANCHOR_MIN = 18 * 60;
    const bedtimeOffsets = logs.map(l => {
      const d = new Date(l.sleepStart);
      const minutesIntoDay = d.getHours() * 60 + d.getMinutes();
      return (minutesIntoDay - ANCHOR_MIN + 1440) % 1440;
    });
    const avgOffset = bedtimeOffsets.reduce((s, v) => s + v, 0) / bedtimeOffsets.length;
    const avgBedtimeMinutes = (avgOffset + ANCHOR_MIN) % 1440;

    return {
      avgDurationMin: Math.round(totalDuration / logs.length),
      avgQuality: Math.round(totalQuality / logs.length),
      avgBedtimeMinutes,
      nightsLogged: logs.length,
    };
  });

  protected readonly weekBars = computed<WeekBar[]>(() => {
    const logs = this.weekLogs();
    const logByDate = new Map(logs.map(l => [l.logDate, l]));

    const days: WeekBar[] = [];
    const todayDate = new Date();
    todayDate.setHours(0, 0, 0, 0);

    const maxDuration = Math.max(
      8 * 60,
      ...logs.map(l => l.durationMinutes),
    );

    for (let i = 6; i >= 0; i--) {
      const d = new Date(todayDate);
      d.setDate(d.getDate() - i);
      const iso = this.toIso(d);
      const log = logByDate.get(iso);
      const duration = log?.durationMinutes ?? 0;
      const heightPct = duration === 0 ? 0 : Math.min(100, (duration / maxDuration) * 100);

      days.push({
        date: iso,
        dayLabel: ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'][d.getDay()],
        durationMin: duration,
        quality: log?.sleepQuality ?? 0,
        heightPct,
        isSelected: iso === this.selectedDate(),
        isToday: iso === this.today,
      });
    }
    return days;
  });

  ngOnInit(): void {
    this.refreshAll();
    this.error.set(false);
  }

  protected onDateChange(value: string): void {
    if (!value) return;
    if (value > this.today) value = this.today;
    this.selectedDate.set(value);
    this.logFormOpen.set(false);
    this.formError.set(null);
    this.refreshDay();
  }

  protected goToBar(date: string): void {
    this.onDateChange(date);
  }

  protected openLogForm(): void {
    this.form.set(this.emptyForm(this.selectedDate()));
    this.formError.set(null);
    this.logFormOpen.set(true);
  }

  protected cancelLogForm(): void {
    this.logFormOpen.set(false);
    this.formError.set(null);
  }

  protected saveLog(): void {
    const f = this.form();
    const err = this.validateForm(f);
    if (err) { this.formError.set(err); return; }

    const request: SleepRequest = {
      logDate: this.selectedDate(),
      sleepStart: this.toLocalDateTime(f.bedtime),
      sleepEnd: this.toLocalDateTime(f.waketime),
      sleepQuality: f.quality,
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);
    this.sleepService.create(request)
      .pipe(
        catchError(e => {
          this.formError.set(this.extractError(e, 'Could not save sleep log.'));
          return of(null);
        }),
        finalize(() => this.saving.set(false)),
      )
      .subscribe(result => {
        if (!result) return;
        this.logFormOpen.set(false);
        this.refreshAll();
      });
  }

  protected openEditModal(): void {
    const log = this.dayLog();
    if (!log) return;
    this.form.set({
      bedtime: this.toDatetimeLocal(log.sleepStart),
      waketime: this.toDatetimeLocal(log.sleepEnd),
      quality: log.sleepQuality,
      notes: log.notes ?? '',
    });
    this.formError.set(null);
    this.editingLog.set(log);
  }

  protected cancelEdit(): void {
    this.editingLog.set(null);
    this.formError.set(null);
  }

  protected saveEdit(): void {
    const log = this.editingLog();
    if (!log) return;
    const f = this.form();
    const err = this.validateForm(f);
    if (err) { this.formError.set(err); return; }

    const request: SleepRequest = {
      logDate: log.logDate,
      sleepStart: this.toLocalDateTime(f.bedtime),
      sleepEnd: this.toLocalDateTime(f.waketime),
      sleepQuality: f.quality,
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);
    this.sleepService.update(log.id, request)
      .pipe(
        catchError(e => {
          this.formError.set(this.extractError(e, 'Could not update sleep log.'));
          return of(null);
        }),
        finalize(() => this.saving.set(false)),
      )
      .subscribe(result => {
        if (!result) return;
        this.editingLog.set(null);
        this.refreshAll();
      });
  }

  protected deleteLog(): void {
    const log = this.dayLog();
    if (!log) return;
    if (!window.confirm('Delete this sleep log? This cannot be undone.')) return;

    this.sleepService.delete(log.id)
      .pipe(catchError(() => of(null)))
      .subscribe(() => this.refreshAll());
  }

  protected patchForm<K extends keyof SleepFormState>(key: K, value: SleepFormState[K]): void {
    this.form.set({ ...this.form(), [key]: value });
  }

  protected formatDuration(minutes: number): string {
    if (!minutes || minutes <= 0) return '—';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return m === 0 ? `${h}h` : `${h}h ${m}m`;
  }

  protected formatTime(iso: string): string {
    const d = new Date(iso);
    return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
  }

  protected formatMinutesAsTime(minutes: number | null): string {
    if (minutes === null) return '—';
    const h = Math.floor(minutes / 60);
    const m = Math.round(minutes % 60);
    return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
  }

  protected qualityLabel(quality: number): string {
    if (quality >= 85) return 'Excellent';
    if (quality >= 70) return 'Good';
    if (quality >= 50) return 'Fair';
    if (quality >= 30) return 'Poor';
    return 'Very poor';
  }

  protected qualityTint(quality: number): string {
    if (quality >= 85) return 'bg-emerald-500/80';
    if (quality >= 70) return 'bg-teal-500/80';
    if (quality >= 50) return 'bg-amber-500/80';
    if (quality >= 30) return 'bg-orange-500/80';
    return 'bg-rose-500/80';
  }

  protected refreshAll(): void {
    this.loading.set(true);
    this.error.set(false);

    forkJoin({
      day: this.sleepService.getByDate(this.selectedDate()).pipe(
        catchError((err: HttpErrorResponse) => {
          if (err.status === 404) return of(null);
          this.error.set(true);
          return of(null);
        }),
      ),
      week: this.sleepService.getLastWeek().pipe(
        catchError(() => { this.error.set(true); return of([] as Sleep[]); }),
      ),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ day, week }) => {
        this.dayLog.set(day);
        this.weekLogs.set(week ?? []);
      });
  }

  private refreshDay(): void {
    this.sleepService.getByDate(this.selectedDate())
      .pipe(catchError((err: HttpErrorResponse) => {
        if (err.status === 404) return of(null);
        return of(null);
      }))
      .subscribe(log => this.dayLog.set(log));
  }

  private validateForm(f: SleepFormState): string | null {
    if (!f.bedtime) return 'Bedtime is required.';
    if (!f.waketime) return 'Wake time is required.';
    if (f.quality < 1 || f.quality > 100) return 'Quality must be 1–100.';

    const start = new Date(f.bedtime);
    const end = new Date(f.waketime);
    if (isNaN(start.getTime()) || isNaN(end.getTime())) return 'Invalid date/time.';
    if (end <= start) return 'Wake time must be after bedtime.';

    const diffHours = (end.getTime() - start.getTime()) / (1000 * 60 * 60);
    if (diffHours > 24) return 'Sleep duration over 24h — please check the times.';

    return null;
  }

  private emptyForm(forDate: string): SleepFormState {
    const bedDate = this.addDays(this.parseIso(forDate), -1);
    const wakeDate = this.parseIso(forDate);
    return {
      bedtime: `${this.toIso(bedDate)}T23:00`,
      waketime: `${this.toIso(wakeDate)}T07:00`,
      quality: 75,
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

  private toLocalDateTime(value: string): string {
    if (!value) return value;
    return value.length === 16 ? `${value}:00` : value;
  }

  private toDatetimeLocal(iso: string): string {
    return iso.slice(0, 16);
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}