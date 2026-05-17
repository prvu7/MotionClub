export type HormoneType = 'DOPAMINE' | 'OXYTOCIN' | 'SEROTONIN' | 'ENDORPHIN';

export const HORMONE_TYPES: HormoneType[] = ['DOPAMINE', 'OXYTOCIN', 'SEROTONIN', 'ENDORPHIN'];

export interface DoseActivity {
  id: number;
  hormoneType: HormoneType;
  activityName: string;
  description: string | null;
  category: string | null;
}

export interface Dose {
  id: number;
  doseActivityId: number;
  hormoneType: HormoneType;
  activityName: string;
  logDate: string;
  intensity: number;
  notes: string | null;
}

export interface DoseRequest {
  doseActivityId: number;
  logDate: string;
  intensity: number;
  notes?: string | null;
}

export interface DoseWeekSummary {
  from: string;
  to: string;
  dopamineCount: number;
  oxytocinCount: number;
  serotoninCount: number;
  endorphinCount: number;
  totalLogs: number;
}