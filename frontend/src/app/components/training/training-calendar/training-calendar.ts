import { Component, EventEmitter, Input, Output, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RunSession, SessionStatus } from '../../../models/run.model';

interface CalendarCell {
  date: Date;
  iso: string;
  dayNumber: number;
  isCurrentMonth: boolean;
  isToday: boolean;
  isFuture: boolean;
  runs: RunSession[];
  statusDots: SessionStatus[];
  moreCount: number; 
}

interface CalendarRow {
  cells: CalendarCell[];
  containsSelected: boolean;
}

@Component({
  selector: 'app-training-calendar',
  imports: [CommonModule],
  templateUrl: './training-calendar.html',
})
export class TrainingCalendar {
  @Input({ required: true }) runs: RunSession[] = [];
  private readonly _month = signal<Date>(this.firstDayOfThisMonth());

  @Input()
  set month(value: Date | null) {
    if (value) this._month.set(firstOfMonth(value));
  }
  get month(): Date {
    return this._month();
  }

  @Output() monthChange = new EventEmitter<Date>();
  @Output() runClick = new EventEmitter<number>();
  @Output() planClick = new EventEmitter<string>(); 

  protected readonly weekdayLabels = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

  protected readonly selectedIso = signal<string | null>(null);

  protected readonly monthLabel = computed(() =>
    this._month().toLocaleDateString(undefined, { month: 'long', year: 'numeric' }),
  );

  protected readonly today = computed(() => toIso(new Date()));

  protected readonly rows = computed<CalendarRow[]>(() => {
    const month = this._month();
    const todayIso = this.today();
    const sel = this.selectedIso();

    const runsByDate = new Map<string, RunSession[]>();
    for (const r of this.runs) {
      const d = new Date(r.dateTime);
      const key = toIso(d);
      const list = runsByDate.get(key);
      if (list) list.push(r);
      else runsByDate.set(key, [r]);
    }

    for (const [, list] of runsByDate) {
      list.sort((a, b) => {
        if (a.status !== b.status) {
          if (a.status === 'PLANNED') return -1;
          if (b.status === 'PLANNED') return 1;
        }
        return new Date(a.dateTime).getTime() - new Date(b.dateTime).getTime();
      });
    }

    const first = firstOfMonth(month);
    const firstWeekday = (first.getDay() + 6) % 7; 
    const gridStart = addDays(first, -firstWeekday);

    const rows: CalendarRow[] = [];
    for (let row = 0; row < 6; row++) {
      const cells: CalendarCell[] = [];
      let containsSelected = false;

      for (let col = 0; col < 7; col++) {
        const d = addDays(gridStart, row * 7 + col);
        const iso = toIso(d);
        const dayRuns = runsByDate.get(iso) ?? [];
        const statusDots = dayRuns.slice(0, 3).map((r) => r.status);
        const moreCount = Math.max(0, dayRuns.length - 3);

        const cell: CalendarCell = {
          date: d,
          iso,
          dayNumber: d.getDate(),
          isCurrentMonth: d.getMonth() === month.getMonth(),
          isToday: iso === todayIso,
          isFuture: iso > todayIso,
          runs: dayRuns,
          statusDots,
          moreCount,
        };
        if (sel && sel === iso) containsSelected = true;
        cells.push(cell);
      }
      rows.push({ cells, containsSelected });

      const lastCellInRow = cells[6];
      if (row >= 4 && !lastCellInRow.isCurrentMonth && lastCellInRow.dayNumber < 15) {
        break;
      }
    }
    return rows;
  });

  protected readonly selectedCell = computed<CalendarCell | null>(() => {
    const sel = this.selectedIso();
    if (!sel) return null;
    for (const row of this.rows()) {
      for (const cell of row.cells) {
        if (cell.iso === sel) return cell;
      }
    }
    return null;
  });

  protected previousMonth(): void {
    const next = addMonths(this._month(), -1);
    this._month.set(next);
    this.selectedIso.set(null);
    this.monthChange.emit(next);
  }

  protected nextMonth(): void {
    const next = addMonths(this._month(), 1);
    this._month.set(next);
    this.selectedIso.set(null);
    this.monthChange.emit(next);
  }

  protected goToToday(): void {
    const today = this.firstDayOfThisMonth();
    this._month.set(today);
    this.selectedIso.set(toIso(new Date()));
    this.monthChange.emit(today);
  }

  protected onCellClick(cell: CalendarCell): void {
    if (cell.runs.length === 0) {
      if (cell.isFuture || cell.isToday) {
        this.planClick.emit(cell.iso);
      }
      return;
    }
    this.selectedIso.set(this.selectedIso() === cell.iso ? null : cell.iso);
  }

  protected onRunClick(runId: number): void {
    this.runClick.emit(runId);
  }

  protected onPlanFromStrip(iso: string): void {
    this.planClick.emit(iso);
  }

  protected clearSelection(): void {
    this.selectedIso.set(null);
  }

  protected cellClasses(cell: CalendarCell): string {
    const classes = ['relative', 'rounded-md', 'p-1.5', 'h-16', 'sm:h-20', 'transition'];

    if (!cell.isCurrentMonth) classes.push('opacity-40');
    if (cell.isToday) {
      classes.push('ring-1', 'ring-mc-accent');
    } else {
      classes.push('ring-1', 'ring-mc-border');
    }
    if (cell.runs.length > 0) {
      classes.push('bg-mc-bg', 'hover:ring-mc-accent', 'cursor-pointer');
    } else if (cell.isFuture || cell.isToday) {
      classes.push('bg-mc-bg/40', 'hover:bg-mc-bg', 'hover:ring-mc-accent', 'cursor-pointer');
    } else {
      classes.push('bg-mc-bg/40');
    }
    return classes.join(' ');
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

  protected formatStripDate(iso: string): string {
    const d = parseIso(iso);
    return d.toLocaleDateString(undefined, {
      weekday: 'long',
      month: 'long',
      day: 'numeric',
    });
  }

  protected formatRunSummary(run: RunSession): string {
    const parts: string[] = [];
    if (run.distanceM) parts.push(`${(run.distanceM / 1000).toFixed(1)} km`);
    if (run.durationSeconds) {
      const m = Math.floor(run.durationSeconds / 60);
      parts.push(`${m} min`);
    }
    return parts.join(' · ') || '—';
  }

  protected runTimeOfDay(run: RunSession): string {
    const d = new Date(run.dateTime);
    return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
  }

  protected runTypeLabel(run: RunSession): string {
    const map: Record<string, string> = {
      EASY: 'Easy',
      TEMPO: 'Tempo',
      INTERVAL: 'Interval',
      LONG_RUN: 'Long run',
      RACE: 'Race',
      RECOVERY_RUN: 'Recovery',
      TRAIL: 'Trail',
    };
    return map[run.runType] ?? run.runType;
  }

  private firstDayOfThisMonth(): Date {
    return firstOfMonth(new Date());
  }
}

function toIso(d: Date): string {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function parseIso(iso: string): Date {
  const [y, m, d] = iso.split('-').map(Number);
  return new Date(y, m - 1, d);
}

function firstOfMonth(d: Date): Date {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}

function addDays(d: Date, days: number): Date {
  const out = new Date(d);
  out.setDate(out.getDate() + days);
  return out;
}

function addMonths(d: Date, months: number): Date {
  return new Date(d.getFullYear(), d.getMonth() + months, 1);
}