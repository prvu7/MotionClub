export interface Recovery {
  id: number;
  date: string;
  sorenessLevel: number;
  fatigueLevel: number;
  stressLevel: number;
  hydrationLevel: number;
  notes: string | null;
}

export interface RecoveryRequest {
  date: string;
  sorenessLevel: number;
  fatigueLevel: number;
  stressLevel: number;
  hydrationLevel: number;
  notes: string | null;
}