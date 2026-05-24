import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, of } from 'rxjs';

import { ReadinessService } from '../../services/readiness.service';
import { MissingRequirement, ReadinessScore } from '../../models/readiness.model';

interface Recommendation {
  title: string;
  message: string;
}

@Component({
  selector: 'app-readiness-widget',
  imports: [CommonModule],
  templateUrl: './readiness-widget.html',
})
export class ReadinessWidget implements OnInit {
  private readonly readinessService = inject(ReadinessService);

  protected readonly loading = signal<boolean>(true);
  protected readonly readiness = signal<ReadinessScore | null>(null);
  protected readonly loadError = signal<boolean>(false);

  protected readonly isAvailable = computed(
    () => this.readiness()?.status === 'AVAILABLE',
  );

  protected readonly missingMessages = computed<string[]>(() => {
    const reqs = this.readiness()?.missingRequirements ?? [];
    return reqs.map(r => this.missingMessage(r));
  });

  protected readonly recommendation = computed<Recommendation | null>(() => {
    const r = this.readiness();
    if (!r || r.status !== 'AVAILABLE' || r.totalScore === null) return null;
    return this.recommendationFor(r.totalScore);
  });

  ngOnInit(): void {
    this.fetchReadiness();
  }

  protected fetchReadiness(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.readinessService.getToday()
      .pipe(
        catchError(() => {
          this.loadError.set(true);
          return of<ReadinessScore | null>(null);
        }),
        finalize(() => this.loading.set(false)),
      )
      .subscribe(r => this.readiness.set(r));
  }

  protected scoreColor(score: number | null): string {
    if (score === null) return 'text-mc-text-faint';
    if (score >= 85) return 'text-emerald-400';
    if (score >= 70) return 'text-mc-accent-soft';
    if (score >= 55) return 'text-mc-accent';
    if (score >= 40) return 'text-amber-400';
    return 'text-red-400';
  }

  protected scoreRingColor(score: number | null): string {
    if (score === null) return '#5C6370';
    if (score >= 85) return '#34D399';
    if (score >= 70) return '#FF9A4D';
    if (score >= 55) return '#FF7A1A';
    if (score >= 40) return '#FBBF24';
    return '#F87171';
  }

  protected ringDashArray(score: number | null): string {
    const circumference = 2 * Math.PI * 52;
    const value = score ?? 0;
    const filled = (value / 100) * circumference;
    return `${filled} ${circumference}`;
  }

  protected barWidth(score: number | null): string {
    return `${score ?? 0}%`;
  }

  protected barColor(score: number | null): string {
    if (score === null) return 'bg-mc-muted';
    if (score >= 85) return 'bg-emerald-400';
    if (score >= 70) return 'bg-mc-accent-soft';
    if (score >= 55) return 'bg-mc-accent';
    if (score >= 40) return 'bg-amber-400';
    return 'bg-red-400';
  }

  private missingMessage(req: MissingRequirement): string {
    switch (req) {
      case 'SLEEP_NOT_LOGGED_TODAY':
        return 'Log your sleep for last night';
      case 'RECOVERY_NOT_LOGGED_TODAY':
        return "Log today's recovery";
      case 'NO_RUNS_IN_LAST_7_DAYS':
        return 'Log at least one run from the past 7 days';
      default:
        return req;
    }
  }

  private recommendationFor(score: number): Recommendation {
    if (score >= 85) {
      return {
        title: 'Go hard',
        message: 'Your body is primed for quality training. Great day for intervals or a long run.',
      };
    }
    if (score >= 70) {
      return {
        title: 'Solid day',
        message: 'Stick to your plan. Steady training is appropriate today.',
      };
    }
    if (score >= 55) {
      return {
        title: 'Easy day',
        message: "Recovery isn't complete. Keep it light and focus on some active recovery.",
      };
    }
    if (score >= 40) {
      return {
        title: 'Prioritize recovery',
        message: 'Your body needs a break. Light jog, walk, or stretching. Avoid intensity today.',
      };
    }
    return {
      title: 'Rest',
      message: 'Take a full rest day. Pushing through now risks injury or illness.',
    };
  }
}