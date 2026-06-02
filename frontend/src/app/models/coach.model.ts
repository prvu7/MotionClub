export type CoachStatus = 'AVAILABLE' | 'NOT_GENERATED_YET' | 'UNAVAILABLE';

export type MissingCoachRequirement = 'NO_RUNS_IN_LAST_28_DAYS';

export interface CoachSummary {
  status: CoachStatus;
  date: string;

  generatedAt: string | null;
  highlights: string | null;
  watchOuts: string | null;
  suggestion: string | null;

  missingRequirements: MissingCoachRequirement[] | null;
}