export type MealType = 'BREAKFAST' | 'LUNCH' | 'DINNER' | 'SNACK' | 'PRE_RUN' | 'POST_RUN';

export interface Meal {
  id: number;
  logDate: string;
  mealType: MealType;
  foodName: string;
  quantity: number;
  unit: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  loggedAt: string;
}

export interface NutritionSummary {
  date: string;

  caloriesTarget: number;
  proteinTargetG: number;
  carbsTargetG: number;
  fatTargetG: number;

  caloriesConsumed: number;
  proteinConsumedG: number;
  carbsConsumedG: number;
  fatConsumedG: number;

  caloriesRemaining: number;
  proteinRemainingG: number;
  carbsRemainingG: number;
  fatRemainingG: number;

  caloriesProgressPct: number;
  proteinProgressPct: number;
  carbsProgressPct: number;
  fatProgressPct: number;

  meals: Meal[];
}