import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, forkJoin, of } from 'rxjs';

import { StravaService } from '../../services/strava.service';
import { CompletedRunService } from '../../services/completed-run.service';
import { StravaConnectionStatus } from '../../models/strava.model';
import { CompletedRun } from '../../models/completed-run.model';

import { ActivityCard } from '../activity-card/activity-card';
import { ActivityDetailModal } from '../activity-detail-modal/activity-detail-modal';

const PAGE_SIZE = 10;

@Component({
  selector: 'app-activities-page',
  imports: [CommonModule, ActivityCard, ActivityDetailModal],
  templateUrl: './activities-page.html',
})
export class ActivitiesPage implements OnInit {
  private readonly stravaService = inject(StravaService);
  private readonly completedRunService = inject(CompletedRunService);

  protected readonly initialLoad = signal<boolean>(true);

  protected readonly connectionStatus = signal<StravaConnectionStatus | null>(null);
  protected readonly activities = signal<CompletedRun[]>([]);
  protected readonly hasMore = signal<boolean>(false);
  protected readonly loadingMore = signal<boolean>(false);

  protected readonly activityDetailRunId = signal<number | null>(null);

  protected readonly isConnected = computed(
    () => this.connectionStatus()?.connected === true && this.connectionStatus()?.needsReAuth === false,
  );

  ngOnInit(): void {
    this.refreshAll();
  }

  private refreshAll(): void {
    this.initialLoad.set(true);

    forkJoin({
      status: this.stravaService.getConnectionStatus().pipe(
        catchError(() => of<StravaConnectionStatus | null>(null)),
      ),
      slice: this.completedRunService.list(PAGE_SIZE, 0).pipe(
        catchError(() => of({ items: [], hasMore: false })),
      ),
    })
      .pipe(finalize(() => this.initialLoad.set(false)))
      .subscribe(({ status, slice }) => {
        this.connectionStatus.set(status);
        this.activities.set(slice.items);
        this.hasMore.set(slice.hasMore);
      });
  }

  protected loadMore(): void {
    if (this.loadingMore() || !this.hasMore()) return;
    this.loadingMore.set(true);
    const offset = this.activities().length;
    this.completedRunService.list(PAGE_SIZE, offset)
      .pipe(
        catchError(() => of({ items: [], hasMore: false })),
        finalize(() => this.loadingMore.set(false)),
      )
      .subscribe(slice => {
        this.activities.set([...this.activities(), ...slice.items]);
        this.hasMore.set(slice.hasMore);
      });
  }

  private refreshFromStart(): void {
    this.completedRunService.list(PAGE_SIZE, 0)
      .pipe(catchError(() => of({ items: [], hasMore: false })))
      .subscribe(slice => {
        this.activities.set(slice.items);
        this.hasMore.set(slice.hasMore);
      });
  }

  protected onActivityCardClick(runId: number): void {
    this.activityDetailRunId.set(runId);
  }

  protected onActivityDetailClose(): void {
    this.activityDetailRunId.set(null);
  }

  protected onActivityUpdated(): void {
    this.activityDetailRunId.set(null);
    this.refreshFromStart();
  }

  protected onActivityDeleted(): void {
    this.activityDetailRunId.set(null);
    this.refreshFromStart();
  }
}