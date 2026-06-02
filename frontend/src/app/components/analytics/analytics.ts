import { Component, OnInit, OnDestroy, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { AnalyticsService } from '../../services/analytics.service';
import { Acwr, AcwrZone, CareerMilestones, CumulativeDistance, Heatmap, PaceTrend, RunTypeBreakdown, VolumeComparison, SleepDurationBucket, SleepRpeCorrelation, TrainingAdherence } from '../../models/analytics.model';
import { CumulativeChartComponent } from '../../components/cumulative-chart/cumulative-chart';
import { PaceTrendChartComponent } from '../../components/pace-trend-chart/pace-trend-chart';
import { RunTypeChartComponent } from '../../components/run-type-chart/run-type-chart';
import { HeatmapChartComponent } from '../../components/heatmap-chart/heatmap-chart';
import { AiCoachCard } from '../ai-coach-card/ai-coach-card';

interface VolumeCardDelta {
  text: string | null;
  tone: 'positive' | 'negative' | 'neutral';
}

interface VolumeCardModel {
  label: string;
  value: string;
  subtitle: string;
  delta: VolumeCardDelta;
  icon: string;
}

interface AcwrCardModel {
  hasRatio: boolean;
  ratioText: string;
  zoneLabel: string;
  zoneTextClass: string;
  indicatorLeftPercent: number;
  maturityNote: string;
}

interface SleepRpeBarModel {
  bucket: SleepDurationBucket;
  bucketLabel: string;
  rpeText: string;
  runCountText: string;
  fillPercent: number;
  hasData: boolean;
}

interface SleepRpeCardModel {
  bars: SleepRpeBarModel[];
  maturityNote: string;
  exclusionsNote: string | null;
}

interface MilestoneCardModel {
  label: string;
  value: string;
  subtitle: string;
  icon: string;
}

interface AdherenceCardModel {
  hasPlans: boolean;
  percentText: string;
  completedFillPercent: number;
  primaryStat: string;
  completedText: string;
  missedText: string;
  bonusText: string | null;
}

@Component({
  selector: 'app-analytics',
  imports: [CommonModule, CumulativeChartComponent, PaceTrendChartComponent, RunTypeChartComponent, HeatmapChartComponent, AiCoachCard],
  templateUrl: './analytics.html',
})
export class AnalyticsPage implements OnInit, OnDestroy {
  private readonly analyticsService = inject(AnalyticsService);

  protected readonly windowDays = signal<number>(7);

  protected readonly volume = signal<VolumeComparison | null>(null);
  protected readonly acwr = signal<Acwr | null>(null);
  protected readonly cumulative = signal<CumulativeDistance | null>(null);
  protected readonly paceTrend = signal<PaceTrend | null>(null);
  protected readonly runTypeBreakdown = signal<RunTypeBreakdown | null>(null);
  protected readonly heatmap = signal<Heatmap | null>(null);
  protected readonly sleepRpe = signal<SleepRpeCorrelation | null>(null);
  protected readonly careerMilestones = signal<CareerMilestones | null>(null);
  protected readonly trainingAdherence = signal<TrainingAdherence | null>(null);

  protected readonly loading = signal<boolean>(true);
  protected readonly error = signal<boolean>(false);

  protected readonly volumeCards = computed<VolumeCardModel[]>(() => {
    const v = this.volume();
    if (!v) return [];

    const { current, previous } = v;

    return [
      {
        label: 'Distance',
        value: this.formatKm(current.totalDistanceMeters),
        subtitle: this.formatRangeLabel(current.startDate, current.endDate),
        delta: this.computePercentDelta(current.totalDistanceMeters, previous.totalDistanceMeters, ' vs previous'),
        icon: 'ti-route',
      },
      {
        label: 'Time',
        value: this.formatHoursMinutes(current.totalDurationSeconds),
        subtitle: this.formatRangeLabel(current.startDate, current.endDate),
        delta: this.computePercentDelta(current.totalDurationSeconds, previous.totalDurationSeconds, ' vs previous'),
        icon: 'ti-clock',
      },
      {
        label: 'Runs',
        value: String(current.runCount),
        subtitle: current.runCount === 1 ? 'run completed' : 'runs completed',
        delta: this.computeAbsoluteDelta(current.runCount, previous.runCount, ' vs previous'),
        icon: 'ti-flag',
      },
      {
        label: 'Elevation',
        value: this.formatElevation(current.totalElevationGainMeters),
        subtitle: 'total ascent',
        delta: this.computeAbsoluteDelta(
          current.totalElevationGainMeters,
          previous.totalElevationGainMeters,
          'm vs previous',
        ),
        icon: 'ti-mountain',
      },
    ];
  });

  protected readonly acwrCard = computed<AcwrCardModel | null>(() => {
    const a = this.acwr();
    if (!a) return null;

    const hasRatio = a.acwr !== null && a.zone !== null;
    const ratioText = hasRatio ? a.acwr!.toFixed(2) : '—';
    const zoneLabel = hasRatio ? this.zoneLabel(a.zone!) : '';
    const zoneTextClass = hasRatio ? this.zoneTextClass(a.zone!) : '';
    const indicatorLeftPercent = hasRatio
      ? Math.min(100, Math.max(0, (a.acwr! / 2.0) * 100))
      : 0;

    let maturityNote: string;
    if (a.maturity === 'WARMING_UP') {
      maturityNote = a.daysOfHistory === 0
        ? 'No runs logged yet — your workload ratio will appear once you have at least a week of training history.'
        : `Logging your baseline — ${a.daysOfHistory} of 28 days of training history. The ratio will appear once you reach a full week.`;
    } else if (!hasRatio) {
      maturityNote = 'No load in your chronic window yet — log a few runs over the next weeks to build a baseline.';
    } else if (a.maturity === 'PRELIMINARY') {
      maturityNote = `Preliminary — the workload was computed on ${a.daysOfHistory} days of training history. It stabilizes once you reach 28 days.`;
    } else {
      maturityNote = 'Based on a full 28 days of training history.';
    }

    return { hasRatio, ratioText, zoneLabel, zoneTextClass, indicatorLeftPercent, maturityNote };
  });

  protected readonly sleepRpeCard = computed<SleepRpeCardModel | null>(() => {
    const s = this.sleepRpe();
    if (!s) return null;

    const bars: SleepRpeBarModel[] = s.buckets.map(b => ({
      bucket: b.bucket,
      bucketLabel: this.bucketLabel(b.bucket),
      rpeText: b.avgRpe !== null ? b.avgRpe.toFixed(1) : '—',
      runCountText:
        b.runCount === 0 ? 'no runs'
        : b.runCount === 1 ? '1 run'
        : `${b.runCount} runs`,
      fillPercent: b.avgRpe !== null ? Math.min(100, Math.max(0, b.avgRpe * 10)) : 0,
      hasData: b.avgRpe !== null,
    }));

    const maturityNote = s.totalPairedRuns === 0
      ? 'Log sleep and RPE on the same day to see how your effort tracks with rest. No matched runs yet.'
      : `Based on ${s.totalPairedRuns} matched ${s.totalPairedRuns === 1 ? 'run' : 'runs'} over the last 8 weeks.`;

    const parts: string[] = [];
    if (s.runsExcludedNoRpe > 0) {
      parts.push(`${s.runsExcludedNoRpe} ${s.runsExcludedNoRpe === 1 ? 'run' : 'runs'} missing RPE`);
    }
    if (s.runsExcludedNoSleep > 0) {
      parts.push(`${s.runsExcludedNoSleep} ${s.runsExcludedNoSleep === 1 ? 'run' : 'runs'} missing sleep`);
    }
    const exclusionsNote = parts.length > 0 ? parts.join(' · ') : null;

    return { bars, maturityNote, exclusionsNote };
  });

  protected readonly milestoneCards = computed<MilestoneCardModel[] | null>(() => {
    const m = this.careerMilestones();
    if (!m) return null;

    return [
      {
        label: 'Total distance',
        value: this.formatKm(m.totalDistanceMeters),
        subtitle: 'All time',
        icon: 'ti-route',
      },
      {
        label: 'Total runs',
        value: String(m.totalRuns),
        subtitle: m.totalRuns === 1 ? 'Run completed' : 'Runs completed',
        icon: 'ti-flag',
      },
      {
        label: 'Total time',
        value: this.formatHoursMinutes(m.totalDurationSeconds),
        subtitle: 'Time spent running',
        icon: 'ti-clock',
      },
    ];
  });

  protected readonly adherenceCard = computed<AdherenceCardModel | null>(() => {
    const a = this.trainingAdherence();
    if (!a) return null;

    if (a.totalPlans === 0) {
      return {
        hasPlans: false,
        percentText: '',
        completedFillPercent: 0,
        primaryStat: 'No planned runs in the last 4 weeks. Create a training plan to track adherence.',
        completedText: '',
        missedText: '',
        bonusText: null,
      };
    }

    const exact = a.adherencePercent!;
    const pct = Math.round(exact);
    const planWord = a.totalPlans === 1 ? 'planned run' : 'planned runs';
    const completedWord = a.completedPlans === 1 ? 'completed' : 'completed';
    const missedWord = a.missedPlans === 1 ? 'missed' : 'missed';

    return {
      hasPlans: true,
      percentText: `${pct}%`,
      completedFillPercent: exact,
      primaryStat: `${a.completedPlans} of ${a.totalPlans} ${planWord} completed · last 4 weeks`,
      completedText: `${a.completedPlans} ${completedWord}`,
      missedText: `${a.missedPlans} ${missedWord}`,
      bonusText: a.bonusRuns > 0
        ? `+${a.bonusRuns} bonus ${a.bonusRuns === 1 ? 'run' : 'runs'} (not planned)`
        : null,
    };
  });

  ngOnInit(): void {
    window.addEventListener('beforeprint', this.handleBeforePrint);
    this.refreshAll();
  }

  protected refreshAll(): void {
    this.loading.set(true);
    this.error.set(false);

    const window = this.windowDays();

    forkJoin({
      volume: this.analyticsService.getVolumeComparison(window).pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      acwr: this.analyticsService.getAcwr().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      cumulative: this.analyticsService.getCumulativeDistance(window).pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      paceTrend: this.analyticsService.getPaceTrend().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      runTypeBreakdown: this.analyticsService.getRunTypeBreakdown().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      heatmap: this.analyticsService.getHeatmap().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      sleepRpe: this.analyticsService.getSleepRpeCorrelation().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      milestones: this.analyticsService.getCareerMilestones().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
      adherence: this.analyticsService.getWorkoutAdherence().pipe(
        catchError(() => { this.error.set(true); return of(null); }),
      ),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ volume, acwr, cumulative, paceTrend, runTypeBreakdown, heatmap, sleepRpe, milestones, adherence }) => {
        this.volume.set(volume);
        this.acwr.set(acwr);
        this.cumulative.set(cumulative);
        this.paceTrend.set(paceTrend);
        this.runTypeBreakdown.set(runTypeBreakdown);
        this.heatmap.set(heatmap);
        this.sleepRpe.set(sleepRpe);
        this.careerMilestones.set(milestones);
        this.trainingAdherence.set(adherence);
      });
  }

  protected readonly today = computed<string>(() => {
    return new Date().toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
  });

  private readonly handleBeforePrint = (): void => {
    window.dispatchEvent(new Event('resize'));
  };

  protected exportPdf(): void {
    const originalTitle = document.title;
    const stamp = new Date().toISOString().slice(0, 10);
    document.title = `motion-club-analytics-${stamp}`;

    requestAnimationFrame(() => {
      window.print();
      document.title = originalTitle;
    });
  }

  ngOnDestroy(): void {
    window.removeEventListener('beforeprint', this.handleBeforePrint);
  }

  protected formatKm(meters: number): string {
    if (meters === 0) return '0 km';
    const km = meters / 1000;
    return km < 10 ? `${km.toFixed(2)} km` : `${km.toFixed(1)} km`;
  }

  protected formatHoursMinutes(seconds: number): string {
    if (seconds === 0) return '0m';
    const h = Math.floor(seconds / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    if (h === 0) return `${m}m`;
    if (m === 0) return `${h}h`;
    return `${h}h ${m}m`;
  }

  protected formatElevation(meters: number): string {
    if (meters === 0) return '0 m';
    return `${meters} m`;
  }

  protected formatRangeLabel(startIso: string, endIso: string): string {
    const start = this.parseIso(startIso);
    const end = this.parseIso(endIso);
    const sameMonth = start.getMonth() === end.getMonth();
    const endMonth = end.toLocaleDateString(undefined, { month: 'short' });
    if (sameMonth) {
      return `${start.getDate()} – ${end.getDate()} ${endMonth}`;
    }
    const startMonth = start.toLocaleDateString(undefined, { month: 'short' });
    return `${start.getDate()} ${startMonth} – ${end.getDate()} ${endMonth}`;
  }

  private computePercentDelta(current: number, previous: number, suffix: string): VolumeCardDelta {
    if (previous === 0) {
      return { text: null, tone: 'neutral' };
    }
    const pct = ((current - previous) / previous) * 100;
    const rounded = Math.round(pct);
    if (rounded === 0) {
      return { text: `0%${suffix}`, tone: 'neutral' };
    }
    const sign = rounded > 0 ? '+' : '';
    return {
      text: `${sign}${rounded}%${suffix}`,
      tone: rounded > 0 ? 'positive' : 'negative',
    };
  }

  private computeAbsoluteDelta(current: number, previous: number, suffix: string): VolumeCardDelta {
    const diff = current - previous;
    if (diff === 0) {
      return { text: `0${suffix}`, tone: 'neutral' };
    }
    const sign = diff > 0 ? '+' : '';
    return {
      text: `${sign}${diff}${suffix}`,
      tone: diff > 0 ? 'positive' : 'negative',
    };
  }

  private bucketLabel(bucket: SleepDurationBucket): string {
    switch (bucket) {
      case 'LESS_THAN_6H':   return '< 6h';
      case 'SIX_TO_SEVEN':   return '6–7h';
      case 'SEVEN_TO_EIGHT': return '7–8h';
      case 'MORE_THAN_8H':   return '> 8h';
    }
  }

  private zoneLabel(zone: AcwrZone): string {
    switch (zone) {
      case 'OPTIMAL':       return 'Optimal';
      case 'CAUTION':       return 'Caution';
      case 'HIGH_RISK':     return 'High risk';
      case 'UNDERTRAINING': return 'Undertraining';
    }
  }

  private zoneTextClass(zone: AcwrZone): string {
    switch (zone) {
      case 'OPTIMAL':       return 'text-emerald-400';
      case 'CAUTION':       return 'text-amber-400';
      case 'HIGH_RISK':     return 'text-rose-500';
      case 'UNDERTRAINING': return 'text-rose-400';
    }
  }

  private parseIso(iso: string): Date {
    const [y, m, d] = iso.split('-').map(Number);
    return new Date(y, m - 1, d);
  }
}