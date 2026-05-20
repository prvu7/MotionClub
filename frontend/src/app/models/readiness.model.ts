export type ReadinessStatus = 'AVAILABLE' | 'UNAVAILABLE';

export type MissingRequirement =
  | 'SLEEP_NOT_LOGGED_TODAY'
  | 'RECOVERY_NOT_LOGGED_TODAY'
  | 'NO_RUNS_IN_LAST_7_DAYS';

export interface ReadinessScore {
  status: ReadinessStatus;
  date: string;

  totalScore: number | null;
  sleepScore: number | null;
  recoveryScore: number | null;
  trainingLoadScore: number | null;

  missingRequirements: MissingRequirement[] | null;
}