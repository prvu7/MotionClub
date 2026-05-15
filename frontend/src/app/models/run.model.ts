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