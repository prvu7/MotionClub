import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, finalize, of } from 'rxjs';

import { CoachService } from '../../services/coach.service';
import { CoachSummary, MissingCoachRequirement } from '../../models/coach.model';

@Component({
  selector: 'app-ai-coach-card',
  imports: [CommonModule],
  templateUrl: './ai-coach-card.html',
  styleUrl: './ai-coach-card.scss',
})
export class AiCoachCard implements OnInit {
  private readonly coachService = inject(CoachService);

  protected readonly loading = signal<boolean>(true);
  protected readonly generating = signal<boolean>(false);
  protected readonly summary = signal<CoachSummary | null>(null);
  protected readonly loadError = signal<boolean>(false);
  protected readonly generateError = signal<string | null>(null);

  protected readonly isAvailable = computed(
    () => this.summary()?.status === 'AVAILABLE',
  );

  protected readonly canGenerate = computed(
    () => this.summary()?.status === 'NOT_GENERATED_YET',
  );

  protected readonly isUnavailable = computed(
    () => this.summary()?.status === 'UNAVAILABLE',
  );

  protected readonly missingMessages = computed<string[]>(() => {
    const reqs = this.summary()?.missingRequirements ?? [];
    return reqs.map(r => this.missingMessage(r));
  });

  protected readonly generatedAtFormatted = computed<string | null>(() => {
    const ts = this.summary()?.generatedAt;
    if (!ts) return null;
    return new Date(ts).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
  });

  ngOnInit(): void {
    this.fetchToday();
  }

  protected fetchToday(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.coachService.getToday()
      .pipe(
        catchError(() => {
          this.loadError.set(true);
          return of<CoachSummary | null>(null);
        }),
        finalize(() => this.loading.set(false)),
      )
      .subscribe(s => this.summary.set(s));
  }

  protected generateToday(): void {
    this.generating.set(true);
    this.generateError.set(null);
    this.coachService.generateToday()
      .pipe(
        catchError((err: HttpErrorResponse) => {
          this.generateError.set(this.extractErrorMessage(err));
          return of<CoachSummary | null>(null);
        }),
        finalize(() => this.generating.set(false)),
      )
      .subscribe(s => {
        if (s) this.summary.set(s);
      });
  }

  private extractErrorMessage(err: HttpErrorResponse): string {
    const body = err.error;
    if (body && typeof body === 'object' && 'message' in body && typeof body.message === 'string') {
      return body.message;
    }
    if (err.status === 502) return 'AI service is unavailable right now. Please try again later.';
    return 'Could not generate summary. Please try again.';
  }

  private missingMessage(req: MissingCoachRequirement): string {
    switch (req) {
      case 'NO_RUNS_IN_LAST_28_DAYS':
        return 'Log at least one run from the past 28 days';
      default:
        return req;
    }
  }
}
