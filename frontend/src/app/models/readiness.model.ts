export interface ReadinessScore {
  date: string;
  effortScore: number;
  nutritionScore: number;
  recoveryScore: number;
  totalScore: number;
  notes: string | null;
}

export type ReadinessStatus = 'COMPLETE' | 'INCOMPLETE';

export type MissingComponentKey = 'SLEEP' | 'MEALS' | 'RECOVERY' | 'NUTRITION_PLAN' | 'NOT_YET_CALCULATED';

export interface MissingComponent {
  component: MissingComponentKey;
  message: string;
}

export interface ReadinessResponse {
  status: ReadinessStatus;
  score: ReadinessScore | null;
  missing: MissingComponent[];
}

export interface MissingComponentMeta {
  label: string;
  icon: string;
  route: string | null;
}

export const MISSING_COMPONENT_META: Record<MissingComponentKey, MissingComponentMeta> = {
  SLEEP: { label: 'Log sleep', icon: 'zzz', route: '/sleep' },
  MEALS: { label: 'Log meals', icon: 'tools-kitchen-2', route: '/nutrition' },
  RECOVERY: { label: 'Log recovery', icon: 'heartbeat', route: '/recovery' },
  NUTRITION_PLAN: { label: 'Set nutrition plan', icon: 'clipboard-list', route: '/nutrition' },
  NOT_YET_CALCULATED: { label: 'Calculate now', icon: 'refresh', route: null },
};