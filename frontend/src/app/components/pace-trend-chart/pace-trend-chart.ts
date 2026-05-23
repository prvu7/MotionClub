import { Component, computed, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import {
  Chart,
  ChartData,
  ChartOptions,
  Filler,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  TimeScale,
  Tooltip,
} from 'chart.js';
import 'chartjs-adapter-date-fns';
import { PaceTrend } from '../../models/analytics.model';

// TimeScale is what we add this step. Everything else is already registered
// by cumulative-chart.ts, but Chart.register is idempotent so re-registering
// here keeps this component self-contained and order-independent.
Chart.register(
  LineController,
  LineElement,
  PointElement,
  LinearScale,
  TimeScale,
  Tooltip,
  Filler,
);

const MC_ACCENT = '#FF7A1A';
const MC_ACCENT_FILL = 'rgba(255, 122, 26, 0.10)';
const MC_TEXT_FAINT = '#5C6370';
const MC_TEXT_DIM = '#9097A3';
const MC_BORDER = '#1F232B';
const MC_SURFACE = '#161A22';

interface PacePoint {
  x: number;
  y: number; 
  runId: number;
  distanceMeters: number;
}

@Component({
  selector: 'app-pace-trend-chart',
  imports: [CommonModule, BaseChartDirective],
  template: `
    @if (isEmpty()) {
      <div class="flex h-64 items-center justify-center text-sm text-mc-text-faint">
        <div class="text-center">
          <i class="ti ti-activity text-3xl text-mc-text-faint"></i>
          <p class="mt-2">No runs in the last 4 weeks</p>
        </div>
      </div>
    } @else {
      <div class="h-64">
        <canvas
          baseChart
          [data]="chartData()"
          [options]="chartOptions"
          type="line">
        </canvas>
      </div>
    }
  `,
})
export class PaceTrendChartComponent {
  readonly data = input.required<PaceTrend>();

  protected readonly isEmpty = computed(() => this.data().points.length === 0);

  protected readonly chartData = computed<ChartData<'line', PacePoint[]>>(() => {
    const points: PacePoint[] = this.data().points.map(p => ({
      x: new Date(p.startedAt).getTime(),
      y: p.avgPaceSecondsPerKm,
      runId: p.runId,
      distanceMeters: p.distanceMeters,
    }));

    return {
      datasets: [
        {
          label: 'Avg pace',
          data: points,
          borderColor: MC_ACCENT,
          backgroundColor: MC_ACCENT_FILL,
          borderWidth: 2,
          fill: false,
          tension: 0.25,
          pointRadius: 4,
          pointHoverRadius: 6,
          pointBackgroundColor: MC_ACCENT,
          pointBorderColor: MC_SURFACE,
          pointBorderWidth: 2,
        },
      ],
    };
  });

  protected readonly chartOptions: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    parsing: false,
    interaction: {
      mode: 'nearest',
      intersect: false,
    },
    plugins: {
      legend: { display: false },
      tooltip: {
        backgroundColor: MC_SURFACE,
        titleColor: '#F4F5F7',
        bodyColor: MC_TEXT_DIM,
        borderColor: MC_BORDER,
        borderWidth: 1,
        padding: 10,
        boxPadding: 4,
        cornerRadius: 8,
        displayColors: false,
        callbacks: {
          title: (items) => {
            if (items.length === 0) return '';
            const ts = items[0].parsed.x;
            if (ts === null) return '';
            return new Date(ts).toLocaleDateString(undefined, {
              weekday: 'short',
              month: 'short',
              day: 'numeric',
            });
          },
          label: (ctx) => {
            const seconds = ctx.parsed.y;
            if (seconds === null) return 'Pace: —';
            const point = ctx.raw as PacePoint;
            const km = point.distanceMeters / 1000;
            const kmLabel = km < 10 ? km.toFixed(2) : km.toFixed(1);
            return `Pace: ${formatPace(seconds)} · ${kmLabel} km`;
          },
        },
      },
    },
    scales: {
      x: {
        type: 'time',
        time: {
          unit: 'week',
          tooltipFormat: 'MMM d',
          displayFormats: {
            week: 'MMM d',
          },
        },
        grid: { display: false },
        border: { display: false },
        ticks: {
          color: MC_TEXT_FAINT,
          font: { size: 11 },
          maxRotation: 0,
        },
      },
      y: {
        reverse: true,
        grid: { color: MC_BORDER },
        border: { display: false },
        ticks: {
          color: MC_TEXT_FAINT,
          font: { size: 11 },
          callback: (value) => formatPace(Number(value)),
        },
      },
    },
    animation: { duration: 600 },
  };
}

function formatPace(secondsPerKm: number): string {
  if (!isFinite(secondsPerKm) || secondsPerKm <= 0) return '—';
  const m = Math.floor(secondsPerKm / 60);
  const s = Math.round(secondsPerKm % 60);
  const mm = s === 60 ? m + 1 : m;
  const ss = s === 60 ? 0 : s;
  return `${mm}:${String(ss).padStart(2, '0')} /km`;
}