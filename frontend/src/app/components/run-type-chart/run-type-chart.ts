import { Component, computed, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RunTypeBreakdown, RunTypeBucket } from '../../models/analytics.model';
import { RunType } from '../../models/planned-run.model';

interface BarRow {
  runType: RunType;
  label: string;
  runCount: number;
  distanceKm: string;
  widthPct: number;
}

@Component({
  selector: 'app-run-type-chart',
  imports: [CommonModule],
  template: `
    @if (isEmpty()) {
      <div class="flex h-48 items-center justify-center text-sm text-mc-text-faint">
        <div class="text-center">
          <i class="ti ti-tag text-3xl text-mc-text-faint"></i>
          <p class="mt-2">No typed runs in the last 4 weeks</p>
          <p class="mt-1 text-xs">Set run types from the activity detail to see your breakdown</p>
        </div>
      </div>
    } @else {
      <div class="space-y-3">
        @for (row of rows(); track row.runType) {
          <div>
            <div class="mb-1.5 flex items-baseline justify-between gap-3 text-sm">
              <span class="font-medium">{{ row.label }}</span>
              <span class="text-mc-text-faint">
                {{ row.runCount }} {{ row.runCount === 1 ? 'run' : 'runs' }}
                <span class="ml-2 text-mc-text-faint">· {{ row.distanceKm }} km</span>
              </span>
            </div>
            <div class="h-2 overflow-hidden rounded-full bg-mc-bg">
              <div
                class="h-full rounded-full bg-mc-accent transition-all"
                [style.width.%]="row.widthPct">
              </div>
            </div>
          </div>
        }
      </div>
    }
  `,
})
export class RunTypeChartComponent {
  readonly data = input.required<RunTypeBreakdown>();

  protected readonly isEmpty = computed(() => this.data().buckets.length === 0);

  protected readonly rows = computed<BarRow[]>(() => {
    const buckets = this.data().buckets;
    const maxCount = Math.max(1, ...buckets.map(b => b.runCount));
    return buckets.map(b => this.toRow(b, maxCount));
  });

  private toRow(bucket: RunTypeBucket, maxCount: number): BarRow {
    const km = bucket.totalDistanceMeters / 1000;
    return {
      runType: bucket.runType,
      label: this.runTypeLabel(bucket.runType),
      runCount: bucket.runCount,
      distanceKm: km < 10 ? km.toFixed(2) : km.toFixed(1),
      widthPct: (bucket.runCount / maxCount) * 100,
    };
  }

  private runTypeLabel(runType: RunType): string {
    switch (runType) {
      case 'EASY': return 'Easy';
      case 'TEMPO': return 'Tempo';
      case 'INTERVAL': return 'Interval';
      case 'LONG': return 'Long';
      case 'RACE': return 'Race';
      case 'RECOVERY': return 'Recovery';
      case 'TRAIL': return 'Trail';
      default: return runType;
    }
  }
}