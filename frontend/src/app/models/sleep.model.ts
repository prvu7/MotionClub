export interface Sleep {
  id: number;
  logDate: string;
  sleepStart: string;
  sleepEnd: string;
  durationMinutes: number;
  sleepQuality: number;
  notes: string | null;
}

export interface SleepRequest {
  logDate: string;
  sleepStart: string;
  sleepEnd: string;
  sleepQuality: number;
  notes?: string | null;
}