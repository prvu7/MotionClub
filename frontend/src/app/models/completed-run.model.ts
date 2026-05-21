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
  maxPaceSecondsPerKm: number;
  elevationGainMeters: number | null;
  elevHighMeters: number | null;
  elevLowMeters: number | null;
  avgHr: number | null;
  maxHr: number | null;
  mapPolyline: string | null;
  manual: boolean;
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