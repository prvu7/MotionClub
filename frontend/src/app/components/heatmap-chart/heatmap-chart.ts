import { Component, computed, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Heatmap } from '../../models/analytics.model';

interface HeatmapDayCell {
  date: string;           
  distanceMeters: number;
  runCount: number;
  intensity: 0 | 1 | 2 | 3 | 4;
  weekColumn: number;      
  dayRow: number;         
  tooltip: string;
}

interface MonthLabel {
  text: string;
  weekColumn: number;
}

const INTENSITY_CLASSES: Record<0 | 1 | 2 | 3 | 4, string> = {
  0: 'bg-mc-muted/40',
  1: 'bg-mc-accent/20',
  2: 'bg-mc-accent/45',
  3: 'bg-mc-accent/70',
  4: 'bg-mc-accent',
};

const WEEKDAY_LABELS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
const VISIBLE_WEEKDAYS = new Set([0, 2, 4]);

@Component({
  selector: 'app-heatmap-chart',
  imports: [CommonModule],
  template: `
    @if (isEmpty()) {
      <div class="flex h-32 items-center justify-center text-sm text-mc-text-faint">
        <div class="text-center">
          <i class="ti ti-calendar-event text-3xl text-mc-text-faint"></i>
          <p class="mt-2">No runs in the last 8 weeks</p>
        </div>
      </div>
    } @else {
      <div class="flex gap-2">
        <!-- Weekday labels column -->
        <div class="flex flex-col gap-1 pt-5 text-[10px] text-mc-text-faint">
          @for (label of weekdayLabels; track $index) {
            <div class="flex h-[14px] items-center">
              @if (label) { {{ label }} } @else { &nbsp; }
            </div>
          }
        </div>

        <!-- Heatmap grid -->
        <div class="flex-1 overflow-x-auto">
          <div class="inline-block">
            <!-- Month labels row -->
            <div class="relative mb-1 h-4 text-[10px] text-mc-text-faint">
              @for (m of monthLabels(); track m.weekColumn) {
                <span
                  class="absolute"
                  [style.left.px]="m.weekColumn * 18">
                  {{ m.text }}
                </span>
              }
            </div>

            <!-- Cells -->
            <div
              class="grid grid-flow-col gap-1"
              [style.grid-template-rows]="'repeat(7, 14px)'">
              @for (cell of cells(); track cell.date) {
                <div
                  class="h-[14px] w-[14px] rounded-sm transition-colors"
                  [class]="intensityClass(cell.intensity)"
                  [title]="cell.tooltip"
                  [style.grid-row]="cell.dayRow + 1"
                  [style.grid-column]="cell.weekColumn + 1">
                </div>
              }
            </div>
          </div>
        </div>
      </div>

      <!-- Legend -->
      <div class="mt-4 flex items-center justify-end gap-2 text-[11px] text-mc-text-faint">
        <span>Less</span>
        <div class="h-[12px] w-[12px] rounded-sm bg-mc-muted/40"></div>
        <div class="h-[12px] w-[12px] rounded-sm bg-mc-accent/20"></div>
        <div class="h-[12px] w-[12px] rounded-sm bg-mc-accent/45"></div>
        <div class="h-[12px] w-[12px] rounded-sm bg-mc-accent/70"></div>
        <div class="h-[12px] w-[12px] rounded-sm bg-mc-accent"></div>
        <span>More</span>
      </div>
    }
  `,
})
export class HeatmapChartComponent {
  readonly data = input.required<Heatmap>();

  protected readonly weekdayLabels = WEEKDAY_LABELS.map((label, i) =>
    VISIBLE_WEEKDAYS.has(i) ? label : '',
  );

  protected readonly isEmpty = computed(() => this.data().cells.length === 0);

  protected readonly cells = computed<HeatmapDayCell[]>(() => {
    const { startDate, endDate, cells } = this.data();
    const start = this.parseIso(startDate);
    const end = this.parseIso(endDate);

    const cellByDate = new Map<string, { distanceMeters: number; runCount: number }>();
    for (const c of cells) {
      cellByDate.set(c.date, { distanceMeters: c.totalDistanceMeters, runCount: c.runCount });
    }

    const activeDistances = cells
      .map(c => c.totalDistanceMeters)
      .filter(d => d > 0)
      .sort((a, b) => a - b);

    const thresholds = this.computeQuartileThresholds(activeDistances);
    const firstWeekday = this.weekdayIndex(start);
    const result: HeatmapDayCell[] = [];

    const cursor = new Date(start);
    let dayOffset = 0;
    while (cursor <= end) {
      const iso = this.toIso(cursor);
      const dayData = cellByDate.get(iso);
      const distanceMeters = dayData?.distanceMeters ?? 0;
      const runCount = dayData?.runCount ?? 0;

      const totalDaysFromStart = dayOffset + firstWeekday;
      const weekColumn = Math.floor(totalDaysFromStart / 7);
      const dayRow = this.weekdayIndex(cursor);

      result.push({
        date: iso,
        distanceMeters,
        runCount,
        intensity: this.intensityForDistance(distanceMeters, thresholds),
        weekColumn,
        dayRow,
        tooltip: this.buildTooltip(cursor, distanceMeters, runCount),
      });

      cursor.setDate(cursor.getDate() + 1);
      dayOffset++;
    }

    return result;
  });

  protected readonly monthLabels = computed<MonthLabel[]>(() => {
    const cellList = this.cells();
    if (cellList.length === 0) return [];

    const labels: MonthLabel[] = [];
    let lastMonthSeen = -1;

    for (const cell of cellList) {
      if (cell.dayRow !== 0) continue;
      const d = this.parseIso(cell.date);
      const month = d.getMonth();
      if (month !== lastMonthSeen) {
        labels.push({
          text: d.toLocaleDateString(undefined, { month: 'short' }),
          weekColumn: cell.weekColumn,
        });
        lastMonthSeen = month;
      }
    }
    return labels;
  });

  protected intensityClass(intensity: 0 | 1 | 2 | 3 | 4): string {
    return INTENSITY_CLASSES[intensity];
  }

  private intensityForDistance(distanceMeters: number, thresholds: number[]): 0 | 1 | 2 | 3 | 4 {
    if (distanceMeters === 0) return 0;
    if (distanceMeters <= thresholds[0]) return 1;
    if (distanceMeters <= thresholds[1]) return 2;
    if (distanceMeters <= thresholds[2]) return 3;
    return 4;
  }

  private computeQuartileThresholds(sortedActiveDistances: number[]): number[] {
    if (sortedActiveDistances.length === 0) return [0, 0, 0];
    const q1 = this.percentile(sortedActiveDistances, 0.25);
    const q2 = this.percentile(sortedActiveDistances, 0.50);
    const q3 = this.percentile(sortedActiveDistances, 0.75);
    return [q1, q2, q3];
  }

  private percentile(sorted: number[], p: number): number {
    if (sorted.length === 0) return 0;
    const idx = Math.floor(sorted.length * p);
    return sorted[Math.min(idx, sorted.length - 1)];
  }

  private buildTooltip(date: Date, distanceMeters: number, runCount: number): string {
    const dateLabel = date.toLocaleDateString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
    });
    if (runCount === 0) {
      return `${dateLabel} · no runs`;
    }
    const km = distanceMeters / 1000;
    const kmLabel = km < 10 ? km.toFixed(2) : km.toFixed(1);
    const runLabel = runCount === 1 ? '1 run' : `${runCount} runs`;
    return `${dateLabel} · ${kmLabel} km · ${runLabel}`;
  }

  private weekdayIndex(date: Date): number {
    const js = date.getDay();
    return js === 0 ? 6 : js - 1;
  }

  private parseIso(iso: string): Date {
    const [y, m, d] = iso.split('-').map(Number);
    return new Date(y, m - 1, d);
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }
}