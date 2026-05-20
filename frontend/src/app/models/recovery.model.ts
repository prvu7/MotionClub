export interface Recovery {
  id: number;
  date: string;
  sorenessLevel: number;
  fatigueLevel: number;
  stressLevel: number;
  hydrationLevel: number;
  recoveryMethod: string | null;
  notes: string | null;
}

export interface RecoveryRequest {
  date: string;
  sorenessLevel: number;
  fatigueLevel: number;
  stressLevel: number;
  hydrationLevel: number;
  recoveryMethod: string | null;
  notes: string | null;
}