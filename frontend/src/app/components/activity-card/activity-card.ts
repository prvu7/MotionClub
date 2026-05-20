import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CompletedRun } from '../../models/completed-run.model';
import { RUN_TYPE_LABELS } from '../../models/planned-run.model';
import { parseUtcDate } from '../../utils/date-utils';

@Component({
  selector: 'app-activity-card',
  imports: [CommonModule],
  templateUrl: './activity-card.html',
})
export class ActivityCard {
  @Input({ required: true }) run!: CompletedRun;

  @Output() cardClicked = new EventEmitter<number>();

  protected onClick(): void {
    this.cardClicked.emit(this.run.id);
  }

  protected formatDate(iso: string): string {
    const d = parseUtcDate(iso);
    return d.toLocaleDateString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
    });
  }

  protected formatTime(iso: string): string {
    const d = parseUtcDate(iso);
    return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
  }

  protected formatDistance(meters: number): string {
    const km = meters / 1000;
    return km >= 10 ? `${km.toFixed(1)}` : `${km.toFixed(2)}`;
  }

  protected formatDuration(seconds: number): string {
    if (!seconds || seconds <= 0) return '—';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    const s = seconds % 60;
    if (h > 0) return `${h}h ${String(m).padStart(2, '0')}m`;
    return `${m}:${String(s).padStart(2, '0')}`;
  }

  protected formatPace(secondsPerKm: number): string {
    if (!secondsPerKm || secondsPerKm <= 0) return '—';
    const m = Math.floor(secondsPerKm / 60);
    const s = secondsPerKm % 60;
    return `${m}:${String(s).padStart(2, '0')}`;
  }

  protected runTypeLabel(): string | null {
    return this.run.runType ? RUN_TYPE_LABELS[this.run.runType] : null;
  }
}