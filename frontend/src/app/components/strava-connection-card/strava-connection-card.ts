import { Component, EventEmitter, Input, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, of } from 'rxjs';
import { StravaConnectionStatus } from '../../models/strava.model';
import { StravaService } from '../../services/strava.service';
import { parseUtcDate } from '../../utils/date-utils';

@Component({
  selector: 'app-strava-connection-card',
  imports: [CommonModule],
  templateUrl: './strava-connection-card.html',
})
export class StravaConnectionCard {
  private readonly stravaService = inject(StravaService);

  @Input({ required: true }) status!: StravaConnectionStatus | null;

  @Output() statusChanged = new EventEmitter<void>();

  @Output() syncRequested = new EventEmitter<void>();

  protected readonly busy = signal<boolean>(false);
  protected readonly error = signal<string | null>(null);

  protected readonly lastSyncLabel = computed(() => {
    const iso = this.status?.lastSyncAt;
    if (!iso) return 'Never synced';
    return 'Last synced ' + this.relativeTime(iso);
  });

  protected onConnect(): void {
    this.busy.set(true);
    this.error.set(null);
    this.stravaService.redirectToAuthorize()
      .pipe(
        catchError(e => {
          this.busy.set(false);
          this.error.set(this.extractError(e, 'Could not open Strava authorization.'));
          return of(null);
        }),
      )
      .subscribe();
  }

  protected onSync(): void {
    this.syncRequested.emit();
  }

  protected onDisconnect(): void {
    if (!window.confirm('Disconnect Strava? Your already-imported runs will stay, but new activities won\'t sync until you reconnect.')) {
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    this.stravaService.disconnect()
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => this.statusChanged.emit(),
        error: (e) => this.error.set(this.extractError(e, 'Could not disconnect from Strava.')),
      });
  }

  protected onReconnect(): void {
    this.onConnect();
  }

  private relativeTime(isoUtc: string): string {
    const past = parseUtcDate(isoUtc);
    const now = new Date();
    const seconds = Math.max(0, Math.floor((now.getTime() - past.getTime()) / 1000));
    if (seconds < 60) return 'just now';
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) return `${minutes}m ago`;
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours}h ago`;
    const days = Math.floor(hours / 24);
    if (days < 7) return `${days}d ago`;
    return past.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}