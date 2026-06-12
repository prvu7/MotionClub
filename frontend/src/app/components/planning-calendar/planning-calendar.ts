import { Component, EventEmitter, Input, Output, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PlannedRun, RUN_TYPE_LABELS } from '../../models/planned-run.model';

interface DayCell {
  date: string;      
  dayLabel: string;    
  dateLabel: string;    
  isToday: boolean;
  run: PlannedRun | null;
}

@Component({
  selector: 'app-planning-calendar',
  imports: [CommonModule],
  templateUrl: './planning-calendar.html',
})
export class PlanningCalendar {
  @Input() set plannedRuns(runs: PlannedRun[]) {
    this._plannedRuns.set(runs);
  }
  private readonly _plannedRuns = signal<PlannedRun[]>([]);

  @Output() dayClicked = new EventEmitter<{ date: string; existingRun: PlannedRun | null }>();

  protected readonly cells = computed<DayCell[]>(() => {
    const runsByDate = new Map<string, PlannedRun>();
    for (const r of this._plannedRuns()) {
      runsByDate.set(r.plannedDate, r);
    }

    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const todayIso = this.toIso(today);

    const cells: DayCell[] = [];
    for (let i = 0; i < 7; i++) {
      const d = new Date(today);
      d.setDate(d.getDate() + i);
      const iso = this.toIso(d);
      cells.push({
        date: iso,
        dayLabel: d.toLocaleDateString(undefined, { weekday: 'short' }),
        dateLabel: String(d.getDate()),
        isToday: iso === todayIso,
        run: runsByDate.get(iso) ?? null,
      });
    }
    return cells;
  });

  protected onCellClick(cell: DayCell): void {
    this.dayClicked.emit({ date: cell.date, existingRun: cell.run });
  }

  protected runTypeLabel(run: PlannedRun): string {
    return RUN_TYPE_LABELS[run.runType];
  }

  protected formatDistance(meters: number | null): string {
    if (!meters || meters <= 0) return '';
    const km = meters / 1000;
    return km >= 10 ? `${km.toFixed(1)} km` : `${km.toFixed(2)} km`;
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }
}