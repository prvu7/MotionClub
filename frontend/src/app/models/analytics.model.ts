import { RunType } from './planned-run.model';

export interface PeriodVolume {
  startDate: string;
  endDate: string;
  totalDistanceMeters: number;
  totalDurationSeconds: number;
  runCount: number;
  totalElevationGainMeters: number;
}

export interface VolumeComparison {
  windowDays: number;
  current: PeriodVolume;
  previous: PeriodVolume;
}

export interface CumulativePoint {
  dayIndex: number;
  cumulativeDistanceMeters: number;
}

export interface CumulativeDistance {
  windowDays: number;
  current: CumulativePoint[];
  previous: CumulativePoint[];
}

export interface PaceTrendPoint {
  runId: number;
  startedAt: string;
  distanceMeters: number;
  avgPaceSecondsPerKm: number;
  runType: RunType | null;
}

export interface PaceTrend {
  points: PaceTrendPoint[];
}

export interface RunTypeBucket {
  runType: RunType;
  runCount: number;
  totalDistanceMeters: number;
}

export interface RunTypeBreakdown {
  windowDays: number;
  buckets: RunTypeBucket[];
}

export interface HeatmapCell {
  date: string;
  totalDistanceMeters: number;
  runCount: number;
}

export interface Heatmap {
  startDate: string;
  endDate: string;
  cells: HeatmapCell[];
}

export type AcwrMaturity = 'WARMING_UP' | 'PRELIMINARY' | 'STABLE';

export type AcwrZone = 'UNDERTRAINING' | 'OPTIMAL' | 'CAUTION' | 'HIGH_RISK';

export interface Acwr {
  maturity: AcwrMaturity;
  zone: AcwrZone | null;
  acwr: number | null;
  acuteLoad: number;
  chronicLoad: number;
  avgDailyAcute: number;
  avgDailyChronic: number;
  daysOfHistory: number;
  acuteWindowStart: string;
  acuteWindowEnd: string;
  chronicWindowStart: string;
  chronicWindowEnd: string;
}

export type SleepDurationBucket = 'LESS_THAN_6H' | 'SIX_TO_SEVEN' | 'SEVEN_TO_EIGHT' | 'MORE_THAN_8H';

export interface SleepRpeBucketStat {
  bucket: SleepDurationBucket;
  avgRpe: number | null;
  runCount: number;
}

export interface SleepRpeCorrelation {
  buckets: SleepRpeBucketStat[];
  totalPairedRuns: number;
  totalRunsInWindow: number;
  runsExcludedNoRpe: number;
  runsExcludedNoSleep: number;
  windowDays: number;
  windowStart: string;
  windowEnd: string;
}

export interface CareerMilestones {
  totalDistanceMeters: number;
  totalDurationSeconds: number;
  totalRuns: number;
}

export interface TrainingAdherence {
  adherencePercent: number | null;
  totalPlans: number;
  completedPlans: number;
  missedPlans: number;
  bonusRuns: number;
  windowDays: number;
  windowStart: string;
  windowEnd: string;
}