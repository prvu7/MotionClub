export type RunType = 'EASY' | 'TEMPO' | 'INTERVAL' | 'LONG_RUN' | 'RACE' | 'RECOVERY_RUN' | 'TRAIL';
export type SessionStatus = 'PLANNED' | 'COMPLETED' | 'SKIPPED' | 'PARTIAL';

export interface RunInterval {
  id: number;
  repeatNumber: number;
  distanceM: number;
  durationSeconds: number;
  paceSecondsPerKm: number;
  avgHeartRate: number;
  restSeconds: number;
  notes: string | null;
}

export interface RunSession {
  id: number;
  dateTime: string; 
  runType: RunType;
  status: SessionStatus;
  distanceM: number | null;
  durationSeconds: number | null;
  avgPaceSecondsPerKm: number | null;
  bestPaceSecondsPerKm: number | null;
  elevationGainM: number | null;
  elevationLossM: number | null;
  avgHeartRate: number | null;
  maxHeartRate: number | null;
  avgCadenceSpm: number | null;
  caloriesBurned: number | null;
  rpe: number | null;
  routeName: string | null;
  notes: string | null;
  intervals: RunInterval[] | null;
}

export interface RunIntervalRequest {
  repeatNumber: number | null;
  distanceM: number | null;
  durationSeconds: number | null;
  paceSecondsPerKm: number | null;
  avgHeartRate: number | null;
  restSeconds: number | null;
  notes: string | null;
}

export interface RunSessionRequest {
  dateTime: string;
  runType: RunType;
  status: SessionStatus;
  distanceM: number | null;
  durationSeconds: number | null;
  avgPaceSecondsPerKm: number | null;
  bestPaceSecondsPerKm: number | null;
  elevationGainM: number | null;
  elevationLossM: number | null;
  avgHeartRate: number | null;
  maxHeartRate: number | null;
  avgCadenceSpm: number | null;
  caloriesBurned: number | null;
  rpe: number | null;
  routeName: string | null;
  notes: string | null;
  intervals: RunIntervalRequest[] | null;
}

export interface RunTypeOption {
  value: RunType;
  label: string;
  icon: string;
}

export const RUN_TYPE_OPTIONS: readonly RunTypeOption[] = [
  { value: 'EASY', label: 'Easy', icon: 'walk' },
  { value: 'TEMPO', label: 'Tempo', icon: 'run' },
  { value: 'INTERVAL', label: 'Interval', icon: 'stairs-up' },
  { value: 'LONG_RUN', label: 'Long run', icon: 'route' },
  { value: 'RACE', label: 'Race', icon: 'trophy' },
  { value: 'RECOVERY_RUN', label: 'Recovery', icon: 'heart' },
  { value: 'TRAIL', label: 'Trail', icon: 'mountain' },
] as const;

export interface SessionStatusOption {
  value: SessionStatus;
  label: string;
  tone: 'planned' | 'completed' | 'skipped' | 'partial';
}

export const SESSION_STATUS_OPTIONS: readonly SessionStatusOption[] = [
  { value: 'PLANNED', label: 'Planned', tone: 'planned' },
  { value: 'COMPLETED', label: 'Completed', tone: 'completed' },
  { value: 'PARTIAL', label: 'Partial', tone: 'partial' },
  { value: 'SKIPPED', label: 'Skipped', tone: 'skipped' },
] as const;