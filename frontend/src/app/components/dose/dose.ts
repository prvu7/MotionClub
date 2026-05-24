import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { DoseService } from '../../services/dose.service';
import { Dose, DoseActivity, DoseRequest, DoseWeekSummary, HormoneType, HORMONE_TYPES } from '../../models/dose.model';
import { DatePicker } from '../date-picker/date-picker';

interface HormoneCard {
  type: HormoneType;
  label: string;
  icon: string;
  count: number;
  isLowest: boolean;
  hasGap: boolean;
  textClass: string;
  bgClass: string;
  softBgClass: string;
  ringClass: string;
}

interface PickerForm {
  activityId: number | null;
  intensity: number;
  notes: string;
}

@Component({
  selector: 'app-dose',
  imports: [CommonModule, FormsModule, DatePicker],
  templateUrl: './dose.html',
  styleUrl: './dose.scss',
})
export class DosePage implements OnInit {
  private readonly doseService = inject(DoseService);

  protected readonly today = this.toIso(new Date());
  protected readonly selectedDate = signal<string>(this.today);

  protected readonly logs = signal<Dose[]>([]);
  protected readonly activities = signal<DoseActivity[]>([]);
  protected readonly weekSummary = signal<DoseWeekSummary | null>(null);

  protected readonly loading = signal<boolean>(true);

  protected readonly pickerHormoneFilter = signal<HormoneType | 'ALL'>('ALL');
  protected readonly pickerForm = signal<PickerForm>(this.emptyPickerForm());
  protected readonly saving = signal<boolean>(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly editingLog = signal<Dose | null>(null);

  protected readonly hormoneTypes = HORMONE_TYPES;

  protected readonly selectedDateLabel = computed(() => {
    const iso = this.selectedDate();
    if (iso === this.today) return 'Today';
    const yesterday = this.toIso(this.addDays(new Date(), -1));
    if (iso === yesterday) return 'Yesterday';
    return this.formatDateLong(iso);
  });

  protected readonly hormoneCards = computed<HormoneCard[]>(() => {
    const s = this.weekSummary();
    const counts: Record<HormoneType, number> = {
      DOPAMINE: s?.dopamineCount ?? 0,
      OXYTOCIN: s?.oxytocinCount ?? 0,
      SEROTONIN: s?.serotoninCount ?? 0,
      ENDORPHIN: s?.endorphinCount ?? 0,
    };

    const values = Object.values(counts);
    const minCount = Math.min(...values);
    const maxCount = Math.max(...values);
    const someoneHasLogged = maxCount > 0;
    const hasGap = someoneHasLogged && minCount < maxCount;

    return HORMONE_TYPES.map(type => ({
      type,
      label: this.hormoneLabel(type),
      icon: this.hormoneIcon(type),
      count: counts[type],
      isLowest: hasGap && counts[type] === minCount,
      hasGap,
      textClass: this.hormoneText(type),
      bgClass: this.hormoneBg(type),
      softBgClass: this.hormoneSoftBg(type),
      ringClass: this.hormoneRing(type),
    }));
  });

  protected readonly lowestHormone = computed<HormoneCard | null>(() => {
    const cards = this.hormoneCards();
    const gapCards = cards.filter(c => c.hasGap && c.isLowest);
    if (gapCards.length !== 1) return null;
    return gapCards[0];
  });

  protected readonly filteredActivities = computed<DoseActivity[]>(() => {
    const filter = this.pickerHormoneFilter();
    const list = this.activities();
    if (filter === 'ALL') return list;
    return list.filter(a => a.hormoneType === filter);
  });

  protected readonly groupedActivities = computed<{ hormone: HormoneType; activities: DoseActivity[] }[]>(() => {
    const filter = this.pickerHormoneFilter();
    const list = this.activities();
    if (filter !== 'ALL') {
      return [{ hormone: filter, activities: list.filter(a => a.hormoneType === filter) }];
    }
    return HORMONE_TYPES
      .map(h => ({ hormone: h, activities: list.filter(a => a.hormoneType === h) }))
      .filter(g => g.activities.length > 0);
  });

  protected readonly selectedActivity = computed<DoseActivity | null>(() => {
    const id = this.pickerForm().activityId;
    if (id === null) return null;
    return this.activities().find(a => a.id === id) ?? null;
  });

  protected readonly canLog = computed(() => this.pickerForm().activityId !== null);

  ngOnInit(): void {
    this.refreshAll();
  }

  protected onDateChange(value: string): void {
    if (!value) return;
    if (value > this.today) value = this.today;
    this.selectedDate.set(value);
    this.formError.set(null);
    this.refreshDay();
  }

  protected setHormoneFilter(value: HormoneType | 'ALL'): void {
    this.pickerHormoneFilter.set(value);
    const current = this.selectedActivity();
    if (value !== 'ALL' && current && current.hormoneType !== value) {
      this.patchPicker('activityId', null);
    }
  }

  protected selectActivity(activity: DoseActivity): void {
    this.patchPicker('activityId', activity.id);
    this.formError.set(null);
  }

  protected patchPicker<K extends keyof PickerForm>(key: K, value: PickerForm[K]): void {
    this.pickerForm.set({ ...this.pickerForm(), [key]: value });
  }

  protected submitLog(): void {
    const f = this.pickerForm();
    if (f.activityId === null) {
      this.formError.set('Pick an activity first.');
      return;
    }
    if (f.intensity < 1 || f.intensity > 10) {
      this.formError.set('Intensity must be 1–10.');
      return;
    }

    const request: DoseRequest = {
      doseActivityId: f.activityId,
      logDate: this.selectedDate(),
      intensity: f.intensity,
      notes: f.notes.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);
    this.doseService.create(request)
      .pipe(
        catchError(e => {
          this.formError.set(this.extractError(e, 'Could not log activity.'));
          return of(null);
        }),
        finalize(() => this.saving.set(false)),
      )
      .subscribe(result => {
        if (!result) return;
        this.pickerForm.set(this.emptyPickerForm());
        this.refreshAll();
      });
  }

  protected openEditModal(log: Dose): void {
    this.editingLog.set({ ...log });
    this.formError.set(null);
  }

  protected cancelEdit(): void {
    this.editingLog.set(null);
    this.formError.set(null);
  }

  protected patchEdit<K extends keyof Dose>(key: K, value: Dose[K]): void {
    const log = this.editingLog();
    if (!log) return;
    this.editingLog.set({ ...log, [key]: value });
  }

  protected saveEdit(): void {
    const log = this.editingLog();
    if (!log) return;
    if (log.intensity < 1 || log.intensity > 10) {
      this.formError.set('Intensity must be 1–10.');
      return;
    }

    const request: DoseRequest = {
      doseActivityId: log.doseActivityId,
      logDate: log.logDate,
      intensity: log.intensity,
      notes: log.notes?.trim() || null,
    };

    this.saving.set(true);
    this.formError.set(null);
    this.doseService.update(log.id, request)
      .pipe(
        catchError(e => {
          this.formError.set(this.extractError(e, 'Could not update log.'));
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

  protected deleteLog(log: Dose): void {
    if (!window.confirm(`Delete "${log.activityName}"? This cannot be undone.`)) return;
    this.doseService.delete(log.id)
      .pipe(catchError(() => of(null)))
      .subscribe(() => this.refreshAll());
  }

  protected hormoneLabel(type: HormoneType): string {
    return type.charAt(0) + type.slice(1).toLowerCase();
  }

  protected hormoneIcon(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'ti-target-arrow';
      case 'OXYTOCIN':  return 'ti-heart-handshake';
      case 'SEROTONIN': return 'ti-sun';
      case 'ENDORPHIN': return 'ti-bolt';
    }
  }

  protected hormoneSubtitle(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'Reward · Achievement';
      case 'OXYTOCIN':  return 'Connection · Warmth';
      case 'SEROTONIN': return 'Calm · Mood';
      case 'ENDORPHIN': return 'Exertion · Release';
    }
  }

  protected hormoneText(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'text-amber-400';
      case 'OXYTOCIN':  return 'text-rose-400';
      case 'SEROTONIN': return 'text-sky-400';
      case 'ENDORPHIN': return 'text-violet-400';
    }
  }

  protected hormoneBg(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'bg-amber-500';
      case 'OXYTOCIN':  return 'bg-rose-500';
      case 'SEROTONIN': return 'bg-sky-500';
      case 'ENDORPHIN': return 'bg-violet-500';
    }
  }

  protected hormoneSoftBg(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'bg-amber-500/15';
      case 'OXYTOCIN':  return 'bg-rose-500/15';
      case 'SEROTONIN': return 'bg-sky-500/15';
      case 'ENDORPHIN': return 'bg-violet-500/15';
    }
  }

  protected hormoneRing(type: HormoneType): string {
    switch (type) {
      case 'DOPAMINE':  return 'ring-amber-500/40';
      case 'OXYTOCIN':  return 'ring-rose-500/40';
      case 'SEROTONIN': return 'ring-sky-500/40';
      case 'ENDORPHIN': return 'ring-violet-500/40';
    }
  }

  protected intensityArray(intensity: number): number[] {
    return Array.from({ length: 10 }, (_, i) => i + 1);
  }

  protected lowestSuggestion(card: HormoneCard): string {
    switch (card.type) {
      case 'DOPAMINE':  return 'Try a small win — finish a task, work hard or just take a cold shower.';
      case 'OXYTOCIN':  return 'Reach out — call a friend, spend time with someone, or hug your pet.';
      case 'SEROTONIN': return 'Get some sunlight, walk mindfully, or write down a few gratitudes.';
      case 'ENDORPHIN': return 'Move hard — go for a run, stretch a bit, or just listen to hyped music.';
    }
  }

  private refreshAll(): void {
    this.loading.set(true);
    forkJoin({
      logs: this.doseService.getByDate(this.selectedDate()).pipe(catchError(() => of([] as Dose[]))),
      activities: this.doseService.getActivities().pipe(catchError(() => of([] as DoseActivity[]))),
      summary: this.doseService.getWeekSummary().pipe(catchError(() => of(null))),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ logs, activities, summary }) => {
        this.logs.set(logs);
        this.activities.set(activities);
        this.weekSummary.set(summary);
      });
  }

  private refreshDay(): void {
    forkJoin({
      logs: this.doseService.getByDate(this.selectedDate()).pipe(catchError(() => of([] as Dose[]))),
      summary: this.doseService.getWeekSummary().pipe(catchError(() => of(null))),
    }).subscribe(({ logs, summary }) => {
      this.logs.set(logs);
      this.weekSummary.set(summary);
    });
  }

  private emptyPickerForm(): PickerForm {
    return { activityId: null, intensity: 5, notes: '' };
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

  private formatDateLong(iso: string): string {
    const [y, m, d] = iso.split('-').map(Number);
    return new Date(y, m - 1, d).toLocaleDateString(undefined, { month: 'long', day: 'numeric' });
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}