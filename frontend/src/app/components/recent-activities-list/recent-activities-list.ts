import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CompletedRun } from '../../models/completed-run.model';
import { ActivityCard } from '../activity-card/activity-card';

@Component({
  selector: 'app-recent-activities-list',
  imports: [CommonModule, ActivityCard],
  templateUrl: './recent-activities-list.html',
})
export class RecentActivitiesList {
  @Input() activities: CompletedRun[] = [];
  @Input() hasMore = false;
  @Input() loadingMore = false;
  @Input() isConnected = false;

  @Output() cardClicked = new EventEmitter<number>();
  @Output() loadMoreClicked = new EventEmitter<void>();
  @Output() syncRequested = new EventEmitter<void>();

  protected onCardClick(id: number): void {
    this.cardClicked.emit(id);
  }

  protected onLoadMore(): void {
    this.loadMoreClicked.emit();
  }

  protected onSyncClick(): void {
    this.syncRequested.emit();
  }
}