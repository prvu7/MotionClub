import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Meal, MealEstimateResponse, MealRequest, NutritionPlan, NutritionPlanRequest, NutritionSummary, FavoriteMeal, FavoriteMealRequest, SuggestedPlan } from '../models/nutrition.model';
import { StreakService } from './streak.service';

@Injectable({ providedIn: 'root' })
export class NutritionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl;
  private readonly streakService = inject(StreakService);

  getDailySummary(date: string): Observable<NutritionSummary> {
    return this.http.get<NutritionSummary>(`${this.baseUrl}/nutrition/summary/${date}`);
  }

  getActivePlan(): Observable<NutritionPlan> {
    return this.http.get<NutritionPlan>(`${this.baseUrl}/nutrition/plans/active`);
  }

  createPlan(request: NutritionPlanRequest): Observable<NutritionPlan> {
    return this.http.post<NutritionPlan>(`${this.baseUrl}/nutrition/plans`, request);
  }

  getMealsByDate(date: string): Observable<Meal[]> {
    return this.http.get<Meal[]>(`${this.baseUrl}/meals/date/${date}`);
  }

  logMeal(request: MealRequest): Observable<Meal> {
    return this.http.post<Meal>(`${this.baseUrl}/meals`, request).pipe(tap(() => this.streakService.refresh()));
  }

  updateMeal(mealId: number, request: MealRequest): Observable<Meal> {
    return this.http.put<Meal>(`${this.baseUrl}/meals/${mealId}`, request);
  }

  deleteMeal(mealId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/meals/${mealId}`);
  }

  estimateMacros(query: string): Observable<MealEstimateResponse> {
    return this.http.post<MealEstimateResponse>(`${this.baseUrl}/meals/estimate`, { query });
  }

  getFavorites(): Observable<FavoriteMeal[]> {
    return this.http.get<FavoriteMeal[]>(`${this.baseUrl}/favorite-meals`);
  }

  addFavorite(request: FavoriteMealRequest): Observable<FavoriteMeal> {
    return this.http.post<FavoriteMeal>(`${this.baseUrl}/favorite-meals`, request);
  }

  deleteFavorite(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/favorite-meals/${id}`);
  }

  getSuggestedPlan(): Observable<SuggestedPlan> {
  return this.http.get<SuggestedPlan>(`${this.baseUrl}/nutrition/plans/suggest`);
}
}