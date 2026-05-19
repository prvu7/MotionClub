export type RunType = 'EASY' | 'TEMPO' | 'INTERVAL' | 'LONG_RUN' | 'RACE' | 'RECOVERY_RUN' | 'TRAIL';
export type SessionStatus = 'PLANNED' | 'COMPLETED' | 'SKIPPED' | 'PARTIAL';
export type WeatherCondition = 'SUNNY' | 'CLOUDY' | 'RAINY' | 'SNOWY' | 'WINDY' | 'INDOOR';
export type SurfaceType = 'ROAD' |'TRACK'| 'TRAIL' | 'TREADMILL' | 'GRASS' | 'MIXED';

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
  weatherCondition: WeatherCondition | null;
  surfaceType: SurfaceType | null;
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
  weatherCondition: WeatherCondition | null;
  surfaceType: SurfaceType | null;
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

export const SURFACE_TYPE_OPTIONS: readonly { value: SurfaceType; label: string }[] = [
  { value: 'ROAD', label: 'Road' },
  { value: 'TRACK', label: 'Track' },
  { value: 'TRAIL', label: 'Trail' },
  { value: 'TREADMILL', label: 'Treadmill' },
  { value: 'GRASS', label: 'Grass' },
  { value: 'MIXED', label: 'Mixed' },
] as const;

export const WEATHER_OPTIONS: readonly { value: WeatherCondition; label: string; icon: string }[] = [
  { value: 'SUNNY', label: 'Sunny', icon: 'sun' },
  { value: 'CLOUDY', label: 'Cloudy', icon: 'cloud' },
  { value: 'RAINY', label: 'Rainy', icon: 'cloud-rain' },
  { value: 'SNOWY', label: 'Snowy', icon: 'snowflake' },
  { value: 'WINDY', label: 'Windy', icon: 'wind' },
  { value: 'INDOOR', label: 'Indoor', icon: 'home' },
] as const;