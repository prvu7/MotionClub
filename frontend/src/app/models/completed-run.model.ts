import { RunType } from './planned-run.model';

export interface CompletedRun {
  id: number;
  stravaActivityId: number;
  name: string;
  runType: RunType | null;
  startedAt: string;
  distanceMeters: number;
  durationSeconds: number;
  avgPaceSecondsPerKm: number;
  elevationGainMeters: number | null;
  avgHr: number | null;
  maxHr: number | null;
  calories: number | null;
  rpe: number | null;
  notes: string | null;
  importedAt: string;
  updatedAt: string;
}

export interface CompletedRunSlice {
  items: CompletedRun[];
  hasMore: boolean;
}

export interface CompletedRunUpdateRequest {
  runType: RunType | null;
  rpe: number | null;
  notes: string | null;
}