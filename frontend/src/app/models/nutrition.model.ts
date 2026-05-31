export type MealType = 'BREAKFAST' | 'LUNCH' | 'DINNER' | 'SNACK' | 'PRE_RUN' | 'POST_RUN';

export const MEAL_TYPES: { value: MealType; label: string }[] = [
  { value: 'BREAKFAST', label: 'Breakfast' },
  { value: 'LUNCH', label: 'Lunch' },
  { value: 'DINNER', label: 'Dinner' },
  { value: 'SNACK', label: 'Snack' },
  { value: 'PRE_RUN', label: 'Pre-run' },
  { value: 'POST_RUN', label: 'Post-run' },
];

export interface Meal {
  id: number;
  logDate: string;
  mealType: MealType;
  foodName: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  loggedAt: string;
}

export interface MealRequest {
  logDate: string;
  mealType: MealType;
  foodName: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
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

export interface NutritionPlan {
  id: number;
  caloriesTarget: number;
  proteinTargetG: number;
  carbsTargetG: number;
  fatTargetG: number;
  effectiveFrom: string;
  effectiveTo: string | null;
  isActive: boolean;
}

export interface NutritionPlanRequest {
  caloriesTarget: number;
  proteinTargetG: number;
  carbsTargetG: number;
  fatTargetG: number;
  effectiveFrom: string;
}

export interface MealEstimateRequest {
  query: string;
}

export interface EstimatedItem {
  name: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
}

export interface MealEstimateResponse {
  query: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  items: EstimatedItem[];
}

export interface FavoriteMeal {
  id: number;
  foodName: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  createdAt: string;
}

export interface FavoriteMealRequest {
  foodName: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
}

export interface SuggestedPlan {
  caloriesTarget: number;
  proteinTargetG: number;
  carbsTargetG: number;
  fatTargetG: number;
}