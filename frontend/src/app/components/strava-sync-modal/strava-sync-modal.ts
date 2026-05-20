import { Component, EventEmitter, OnInit, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';
import { StravaActivityPreview } from '../../models/strava.model';
import { StravaService } from '../../services/strava.service';
import { parseUtcDate } from '../../utils/date-utils';

@Component({
  selector: 'app-strava-sync-modal',
  imports: [CommonModule, FormsModule],
  templateUrl: './strava-sync-modal.html',
})
export class StravaSyncModal implements OnInit {
  private readonly stravaService = inject(StravaService);

  @Output() closed = new EventEmitter<void>();
  @Output() imported = new EventEmitter<void>();

  protected readonly loading = signal<boolean>(true);
  protected readonly loadError = signal<string | null>(null);
  protected readonly activities = signal<StravaActivityPreview[]>([]);
  protected readonly lookbackDays = signal<number>(30);

  protected readonly selected = signal<Set<number>>(new Set());

  protected readonly importing = signal<boolean>(false);
  protected readonly importError = signal<string | null>(null);

  protected readonly selectableActivities = computed(() =>
    this.activities().filter(a => !a.alreadyImported)
  );

  protected readonly selectedCount = computed(() => this.selected().size);

  protected readonly allSelectableSelected = computed(() => {
    const selectable = this.selectableActivities();
    if (selectable.length === 0) return false;
    const sel = this.selected();
    return selectable.every(a => sel.has(a.stravaActivityId));
  });

  ngOnInit(): void {
    this.loadPreview();
  }

  private loadPreview(): void {
    this.loading.set(true);
    this.loadError.set(null);
    this.stravaService.syncPreview()
      .pipe(
        catchError(e => {
          this.loadError.set(this.extractError(e, 'Could not load Strava activities.'));
          return of(null);
        }),
        finalize(() => this.loading.set(false)),
      )
      .subscribe(response => {
        if (!response) return;
        this.activities.set(response.activities);
        this.lookbackDays.set(response.lookbackDays);
        const defaultSelected = new Set<number>();
        for (const a of response.activities) {
          if (!a.alreadyImported) defaultSelected.add(a.stravaActivityId);
        }
        this.selected.set(defaultSelected);
      });
  }

  protected toggle(stravaActivityId: number, alreadyImported: boolean): void {
    if (alreadyImported) return;
    const sel = new Set(this.selected());
    if (sel.has(stravaActivityId)) sel.delete(stravaActivityId);
    else sel.add(stravaActivityId);
    this.selected.set(sel);
  }

  protected toggleAll(): void {
    const selectable = this.selectableActivities();
    if (this.allSelectableSelected()) {
      this.selected.set(new Set());
    } else {
      this.selected.set(new Set(selectable.map(a => a.stravaActivityId)));
    }
  }

  protected onBackdropClick(): void {
    if (this.importing()) return;
    this.closed.emit();
  }

  protected onCloseClick(): void {
    if (this.importing()) return;
    this.closed.emit();
  }

  protected importSelected(): void {
    const ids = Array.from(this.selected());
    if (ids.length === 0) return;

    this.importing.set(true);
    this.importError.set(null);
    this.stravaService.syncImport(ids)
      .pipe(
        catchError(e => {
          this.importError.set(this.extractError(e, 'Import failed.'));
          return of(null);
        }),
        finalize(() => this.importing.set(false)),
      )
      .subscribe(result => {
        if (result) this.imported.emit();
      });
  }

  protected formatDateTime(iso: string): string {
    const d = parseUtcDate(iso);
    return d.toLocaleString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
  }

  protected formatDistance(meters: number): string {
    const km = meters / 1000;
    return km >= 10 ? `${km.toFixed(1)}` : `${km.toFixed(2)}`;
  }

  protected formatDuration(seconds: number): string {
    if (!seconds || seconds <= 0) return '—';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    if (h > 0) return `${h}h ${String(m).padStart(2, '0')}m`;
    return `${m}m`;
  }

  protected sportTypeLabel(sportType: string): string {
    if (sportType === 'TrailRun') return 'Trail';
    if (sportType === 'VirtualRun') return 'Virtual';
    return 'Run';
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}