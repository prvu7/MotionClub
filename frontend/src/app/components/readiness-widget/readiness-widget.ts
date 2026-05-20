import { Component, Input, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CompletedRun } from '../../models/completed-run.model';
import { parseUtcDate } from '../../utils/date-utils';

@Component({
  selector: 'app-readiness-widget',
  imports: [CommonModule],
  templateUrl: './readiness-widget.html',
})
export class ReadinessWidget {
  @Input() recentRuns: CompletedRun[] = [];

  protected readonly weekSummary = computed(() => {
    const cutoff = new Date();
    cutoff.setHours(0, 0, 0, 0);
    cutoff.setDate(cutoff.getDate() - 6);

    const eligible = this.recentRuns.filter(r => {
      const started = parseUtcDate(r.startedAt);
      return started >= cutoff;
    });

    const totalMeters = eligible.reduce((s, r) => s + r.distanceMeters, 0);
    const totalSeconds = eligible.reduce((s, r) => s + r.durationSeconds, 0);

    return {
      runCount: eligible.length,
      totalKm: Math.round(totalMeters / 100) / 10,
      totalDurationSec: totalSeconds,
    };
  });

  protected formatDuration(seconds: number): string {
    if (!seconds || seconds <= 0) return '—';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    if (h === 0) return `${m}m`;
    return `${h}h ${String(m).padStart(2, '0')}m`;
  }
}