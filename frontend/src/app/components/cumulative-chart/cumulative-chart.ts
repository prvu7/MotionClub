import { Component, computed, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { CategoryScale, Chart, ChartData, ChartOptions, Filler, LineController, LineElement, LinearScale, PointElement, Tooltip } from 'chart.js';
import { CumulativeDistance } from '../../models/analytics.model';

Chart.register(
  LineController,
  LineElement,
  PointElement,
  LinearScale,
  CategoryScale,
  Tooltip,
  Filler,
);

const MC_ACCENT = '#FF7A1A';
const MC_ACCENT_FILL = 'rgba(255, 122, 26, 0.10)';
const MC_TEXT_FAINT = '#5C6370';
const MC_TEXT_DIM = '#9097A3';
const MC_BORDER = '#1F232B';
const MC_SURFACE = '#161A22';

@Component({
  selector: 'app-cumulative-chart',
  imports: [CommonModule, BaseChartDirective],
  template: `
    @if (isEmpty()) {
      <div class="flex h-64 items-center justify-center text-sm text-mc-text-faint">
        <div class="text-center">
          <i class="ti ti-chart-line text-3xl text-mc-text-faint"></i>
          <p class="mt-2">No distance to chart yet</p>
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
export class CumulativeChartComponent {
  readonly data = input.required<CumulativeDistance>();

  protected readonly isEmpty = computed(() => {
    const d = this.data();
    const currentTotal = d.current.length > 0
      ? d.current[d.current.length - 1].cumulativeDistanceMeters
      : 0;
    const previousTotal = d.previous.length > 0
      ? d.previous[d.previous.length - 1].cumulativeDistanceMeters
      : 0;
    return currentTotal === 0 && previousTotal === 0;
  });

  protected readonly chartData = computed<ChartData<'line'>>(() => {
    const d = this.data();
    const labels = d.current.map(p => `Day ${p.dayIndex + 1}`);

    return {
      labels,
      datasets: [
        {
          label: `This ${d.windowDays} days`,
          data: d.current.map(p => p.cumulativeDistanceMeters / 1000),
          borderColor: MC_ACCENT,
          backgroundColor: MC_ACCENT_FILL,
          borderWidth: 2,
          fill: true,
          tension: 0.25,
          pointRadius: 3,
          pointHoverRadius: 5,
          pointBackgroundColor: MC_ACCENT,
          pointBorderColor: MC_SURFACE,
          pointBorderWidth: 2,
        },
        {
          label: `Previous ${d.windowDays} days`,
          data: d.previous.map(p => p.cumulativeDistanceMeters / 1000),
          borderColor: MC_TEXT_FAINT,
          backgroundColor: 'transparent',
          borderWidth: 2,
          borderDash: [6, 4],
          fill: false,
          tension: 0.25,
          pointRadius: 2,
          pointHoverRadius: 4,
          pointBackgroundColor: MC_TEXT_FAINT,
          pointBorderColor: MC_SURFACE,
          pointBorderWidth: 2,
        },
      ],
    };
  });

  protected readonly chartOptions: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
      mode: 'index',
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
        displayColors: true,
        callbacks: {
          label: (ctx) => {
            const km = ctx.parsed.y;
            const label = ctx.dataset.label ?? '';
            if (km === null) return `${label}: —`;
            return `${label}: ${km < 10 ? km.toFixed(2) : km.toFixed(1)} km`;
          },
        },
      },
    },
    scales: {
      x: {
        grid: { display: false },
        border: { display: false },
        ticks: {
          color: MC_TEXT_FAINT,
          font: { size: 11 },
        },
      },
      y: {
        beginAtZero: true,
        grid: {
          color: MC_BORDER,
        },
        border: { display: false },
        ticks: {
          color: MC_TEXT_FAINT,
          font: { size: 11 },
          callback: (value) => `${value} km`,
        },
      },
    },
    animation: {
      duration: 600,
    },
  };
}