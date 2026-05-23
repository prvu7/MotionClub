export type RunType =
  | 'EASY'
  | 'TEMPO'
  | 'INTERVAL'
  | 'LONG'
  | 'RECOVERY'
  | 'RACE'
  | 'TRAIL';

export const RUN_TYPES: RunType[] = [
  'EASY',
  'TEMPO',
  'INTERVAL',
  'LONG',
  'RECOVERY',
  'RACE',
  'TRAIL',
];

export const RUN_TYPE_LABELS: Record<RunType, string> = {
  EASY: 'Easy',
  TEMPO: 'Tempo',
  INTERVAL: 'Interval',
  LONG: 'Long',
  RECOVERY: 'Recovery',
  RACE: 'Race',
  TRAIL: 'Trail',
};

export interface PlannedRun {
  id: number;
  runType: RunType;
  plannedDate: string;
  targetDistanceM: number | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PlannedRunRequest {
  runType: RunType;
  plannedDate: string;
  targetDistanceM?: number | null;
  notes?: string | null;
}