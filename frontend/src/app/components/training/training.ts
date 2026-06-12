import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, forkJoin, of } from 'rxjs';

import { StravaService } from '../../services/strava.service';
import { PlannedRunService } from '../../services/planned-run.service';
import { CompletedRunService } from '../../services/completed-run.service';
import { StravaConnectionStatus } from '../../models/strava.model';
import { PlannedRun } from '../../models/planned-run.model';
import { CompletedRun } from '../../models/completed-run.model';

import { StravaConnectionCard } from '../strava-connection-card/strava-connection-card';
import { ReadinessWidget } from '../readiness-widget/readiness-widget';
import { PlanningCalendar } from '../planning-calendar/planning-calendar';
import { PlanRunModal } from '../plan-run-modal/plan-run-modal';
import { RecentActivitiesList } from '../recent-activities-list/recent-activities-list';
import { ActivityDetailModal } from '../activity-detail-modal/activity-detail-modal';
import { StravaSyncModal } from '../strava-sync-modal/strava-sync-modal';

const RECENT_WINDOW_LIMIT = 50;
const SEVEN_DAYS_MS = 7 * 24 * 60 * 60 * 1000;

@Component({
  selector: 'app-training',
  imports: [
    CommonModule,
    StravaConnectionCard,
    ReadinessWidget,
    PlanningCalendar,
    PlanRunModal,
    RecentActivitiesList,
    ActivityDetailModal,
    StravaSyncModal,
  ],
  templateUrl: './training.html',
})
export class Training implements OnInit {
  private readonly stravaService = inject(StravaService);
  private readonly plannedRunService = inject(PlannedRunService);
  private readonly completedRunService = inject(CompletedRunService);

  protected readonly initialLoad = signal<boolean>(true);

  protected readonly connectionStatus = signal<StravaConnectionStatus | null>(null);
  protected readonly plannedRuns = signal<PlannedRun[]>([]);

  protected readonly weeklyRuns = signal<CompletedRun[]>([]);
  protected readonly hasAnyRuns = signal<boolean>(false);

  protected readonly planRunModalState = signal<
    { mode: 'create'; prefillDate: string }
    | { mode: 'edit'; run: PlannedRun }
    | null
  >(null);

  protected readonly activityDetailRunId = signal<number | null>(null);
  protected readonly syncModalOpen = signal<boolean>(false);

  protected readonly isConnected = computed(
    () => this.connectionStatus()?.connected === true
       && this.connectionStatus()?.needsReAuth === false,
  );

  ngOnInit(): void {
    this.refreshAll();
  }

  private sevenDaysAgoIso(): string {
    return new Date(Date.now() - SEVEN_DAYS_MS).toISOString().slice(0, 19);
  }

  private refreshAll(): void {
    this.initialLoad.set(true);

    forkJoin({
      status: this.stravaService.getConnectionStatus().pipe(
        catchError(() => of<StravaConnectionStatus | null>(null)),
      ),
      planned: this.plannedRunService.getWindow().pipe(
        catchError(() => of<PlannedRun[]>([])),
      ),
      weekly: this.completedRunService.list(RECENT_WINDOW_LIMIT, 0, this.sevenDaysAgoIso()).pipe(
        catchError(() => of({ items: [], hasMore: false })),
      ),
      anyProbe: this.completedRunService.list(1, 0).pipe(
        catchError(() => of({ items: [], hasMore: false })),
      ),
    })
      .pipe(finalize(() => this.initialLoad.set(false)))
      .subscribe(({ status, planned, weekly, anyProbe }) => {
        this.connectionStatus.set(status);
        this.plannedRuns.set(planned);
        this.weeklyRuns.set(weekly.items);
        this.hasAnyRuns.set(anyProbe.items.length > 0);
      });
  }

  protected refreshConnectionStatus(): void {
    this.stravaService.getConnectionStatus()
      .pipe(catchError(() => of<StravaConnectionStatus | null>(null)))
      .subscribe(s => this.connectionStatus.set(s));
  }

  protected refreshPlannedRuns(): void {
    this.plannedRunService.getWindow()
      .pipe(catchError(() => of<PlannedRun[]>([])))
      .subscribe(runs => this.plannedRuns.set(runs));
  }

  protected refreshCompletedRunsFromStart(): void {
    forkJoin({
      weekly: this.completedRunService.list(RECENT_WINDOW_LIMIT, 0, this.sevenDaysAgoIso()).pipe(
        catchError(() => of({ items: [], hasMore: false })),
      ),
      anyProbe: this.completedRunService.list(1, 0).pipe(
        catchError(() => of({ items: [], hasMore: false })),
      ),
    }).subscribe(({ weekly, anyProbe }) => {
      this.weeklyRuns.set(weekly.items);
      this.hasAnyRuns.set(anyProbe.items.length > 0);
    });
  }

  protected onCalendarDayClick(payload: { date: string; existingRun: PlannedRun | null }): void {
    if (payload.existingRun) {
      this.planRunModalState.set({ mode: 'edit', run: payload.existingRun });
    } else {
      this.planRunModalState.set({ mode: 'create', prefillDate: payload.date });
    }
  }

  protected onPlanRunModalClose(): void {
    this.planRunModalState.set(null);
  }

  protected onPlanRunSaved(): void {
    this.planRunModalState.set(null);
    this.refreshPlannedRuns();
  }

  protected onActivityCardClick(runId: number): void {
    this.activityDetailRunId.set(runId);
  }

  protected onActivityDetailClose(): void {
    this.activityDetailRunId.set(null);
  }

  protected onActivityUpdated(): void {
    this.activityDetailRunId.set(null);
    this.refreshCompletedRunsFromStart();
  }

  protected onActivityDeleted(): void {
    this.activityDetailRunId.set(null);
    this.refreshCompletedRunsFromStart();
  }

  protected onSyncRequested(): void {
    this.syncModalOpen.set(true);
  }

  protected onSyncModalClose(): void {
    this.syncModalOpen.set(false);
  }

  protected onSyncImported(): void {
    this.syncModalOpen.set(false);
    this.refreshConnectionStatus();
    this.refreshCompletedRunsFromStart();
  }
}