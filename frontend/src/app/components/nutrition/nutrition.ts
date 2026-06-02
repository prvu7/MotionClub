import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize, of } from 'rxjs';

import { NutritionService } from '../../services/nutrition.service';
import { DatePicker } from '../date-picker/date-picker';
import { MEAL_TYPES, Meal, MealEstimateResponse, MealRequest, MealType, NutritionPlanRequest, NutritionSummary, FavoriteMeal } from '../../models/nutrition.model';
import { MessageService } from '../../services/message.service';

interface EstimateDraft {
  query: string;
  foodName: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  mealType: MealType;
}

interface PlanForm {
  caloriesTarget: number | null;
  proteinTargetG: number | null;
  carbsTargetG: number | null;
  fatTargetG: number | null;
  effectiveFrom: string;
}

interface MealForm {
  id: number;
  logDate: string;
  mealType: MealType;
  foodName: string;
  calories: number | null;
  proteinG: number | null;
  carbsG: number | null;
  fatG: number | null;
}

@Component({
  selector: 'app-nutrition',
  imports: [CommonModule, FormsModule, DatePicker],
  templateUrl: './nutrition.html',
  styleUrl: './nutrition.scss',
})
export class Nutrition implements OnInit {
  private readonly nutritionService = inject(NutritionService);
  private readonly messageService = inject(MessageService);

  readonly mealTypes = MEAL_TYPES;

  protected readonly selectedDate = signal<string>(this.todayIso());
  protected readonly today = this.todayIso();

  protected readonly summary = signal<NutritionSummary | null>(null);
  protected readonly loadingSummary = signal(false);
  protected readonly errorSummary = signal(false);

  protected readonly hasPlan = computed(() => {
    const s = this.summary();
    return !!(s && s.caloriesTarget != null);
  });

  protected readonly estimateQuery = signal('');
  protected readonly estimateLoading = signal(false);
  protected readonly estimateError = signal<string | null>(null);
  protected readonly estimateDraft = signal<EstimateDraft | null>(null);
  protected readonly estimateSaving = signal(false);

  protected readonly planModalOpen = signal(false);
  protected readonly planForm = signal<PlanForm>(this.emptyPlanForm());
  protected readonly planSaving = signal(false);
  protected readonly planError = signal<string | null>(null);

  protected readonly mealModalOpen = signal(false);
  protected readonly mealForm = signal<MealForm | null>(null);
  protected readonly mealSaving = signal(false);
  protected readonly mealError = signal<string | null>(null);

  protected readonly favorites = signal<FavoriteMeal[]>([]);
  protected readonly favoritesError = signal<string | null>(null);

  protected readonly suggestLoading = signal(false);

  protected readonly caloriesProgressDash = computed(() => {
    const s = this.summary();
    if (!s || s.caloriesTarget == null) return '0, 314';
    const pct = Math.min(100, (s.caloriesConsumed / s.caloriesTarget) * 100);
    const filled = (314.159 * pct) / 100;
    return `${filled}, 314.159`;
  });

  ngOnInit(): void {
    this.loadSummary();
    this.loadFavorites();
  }

  onDateChange(value: string): void {
    if (!value) return;
    this.selectedDate.set(value);
    this.loadSummary();
    this.cancelEstimate();
  }

  private loadSummary(): void {
    this.loadingSummary.set(true);
    this.errorSummary.set(false);
    this.nutritionService
      .getDailySummary(this.selectedDate())
      .pipe(
        catchError(() => {
          this.errorSummary.set(true);
          return of(null);
        }),
        finalize(() => this.loadingSummary.set(false))
      )
      .subscribe(data => this.summary.set(data));
  }

  runEstimate(): void {
    const query = this.estimateQuery().trim();
    if (!query) return;

    this.estimateLoading.set(true);
    this.estimateError.set(null);
    this.estimateDraft.set(null);

    this.nutritionService
      .estimateMacros(query)
      .pipe(
        catchError(err => {
          const msg =
            err?.error?.message ??
            'Could not estimate macros. Try rewording, or log the meal manually.';
          this.estimateError.set(msg);
          return of(null);
        }),
        finalize(() => this.estimateLoading.set(false))
      )
      .subscribe((res: MealEstimateResponse | null) => {
        if (!res) return;
        this.estimateDraft.set({
          query: res.query,
          foodName: this.shortFoodName(res),
          calories: res.calories ?? 0,
          proteinG: res.proteinG ?? 0,
          carbsG: res.carbsG ?? 0,
          fatG: res.fatG ?? 0,
          mealType: this.guessMealTypeForNow(),
        });
      });
  }

  cancelEstimate(): void {
    this.estimateQuery.set('');
    this.estimateDraft.set(null);
    this.estimateError.set(null);
  }

  commitEstimate(): void {
    const draft = this.estimateDraft();
    if (!draft) return;

    if (!this.draftIsValid(draft)) {
      this.estimateError.set('Please fill all required fields with valid values.');
      return;
    }

    const request: MealRequest = {
      logDate: this.selectedDate(),
      mealType: draft.mealType,
      foodName: draft.foodName.trim(),
      calories: Math.max(0, Math.round(draft.calories)),
      proteinG: this.nonNegative(draft.proteinG),
      carbsG: this.nonNegative(draft.carbsG),
      fatG: this.nonNegative(draft.fatG),
    };

    this.estimateSaving.set(true);
    this.estimateError.set(null);

    this.nutritionService
      .logMeal(request)
      .pipe(
        catchError(err => {
          this.estimateError.set(err?.error?.message ?? 'Failed to save meal.');
          return of(null);
        }),
        finalize(() => this.estimateSaving.set(false))
      )
      .subscribe(meal => {
        if (!meal) return;
        this.cancelEstimate();
        this.loadSummary();
      });
  }

  patchDraft<K extends keyof EstimateDraft>(key: K, value: EstimateDraft[K]): void {
    const current = this.estimateDraft();
    if (!current) return;
    this.estimateDraft.set({ ...current, [key]: value });
  }

  openPlanModal(): void {
    const s = this.summary();
    this.planForm.set(
      s && s.caloriesTarget != null
        ? {
            caloriesTarget: s.caloriesTarget,
            proteinTargetG: s.proteinTargetG ?? 0,
            carbsTargetG: s.carbsTargetG ?? 0,
            fatTargetG: s.fatTargetG ?? 0,
            effectiveFrom: this.todayIso(),
          }
        : this.emptyPlanForm()
    );
    this.planError.set(null);
    this.planModalOpen.set(true);
  }

  closePlanModal(): void {
    this.planModalOpen.set(false);
    this.planError.set(null);
  }

  patchPlanForm<K extends keyof PlanForm>(key: K, value: PlanForm[K]): void {
    this.planForm.set({ ...this.planForm(), [key]: value });
  }

  submitPlan(): void {
    const f = this.planForm();
    if (!this.planFormIsValid(f)) {
      this.planError.set('Please fill all targets with valid values (calories ≥ 1000, macros ≥ 0).');
      return;
    }

    const request: NutritionPlanRequest = {
      caloriesTarget: f.caloriesTarget!,
      proteinTargetG: f.proteinTargetG!,
      carbsTargetG: f.carbsTargetG!,
      fatTargetG: f.fatTargetG!,
      effectiveFrom: f.effectiveFrom,
    };

    this.planSaving.set(true);
    this.planError.set(null);

    this.nutritionService
      .createPlan(request)
      .pipe(
        catchError(err => {
          this.planError.set(err?.error?.message ?? 'Failed to save plan.');
          return of(null);
        }),
        finalize(() => this.planSaving.set(false))
      )
      .subscribe(plan => {
        if (!plan) return;
        this.closePlanModal();
        this.loadSummary();
      });
  }

  openMealModal(meal: Meal): void {
    this.mealForm.set({
      id: meal.id,
      logDate: meal.logDate,
      mealType: meal.mealType,
      foodName: meal.foodName,
      calories: meal.calories,
      proteinG: meal.proteinG,
      carbsG: meal.carbsG,
      fatG: meal.fatG,
    });
    this.mealError.set(null);
    this.mealModalOpen.set(true);
  }

  closeMealModal(): void {
    this.mealModalOpen.set(false);
    this.mealForm.set(null);
    this.mealError.set(null);
  }

  patchMealForm<K extends keyof MealForm>(key: K, value: MealForm[K]): void {
    const current = this.mealForm();
    if (!current) return;
    this.mealForm.set({ ...current, [key]: value });
  }

  submitMealEdit(): void {
    const f = this.mealForm();
    if (!f || !this.mealFormIsValid(f)) {
      this.mealError.set('Please fill all required fields with valid values.');
      return;
    }

    const request: MealRequest = {
      logDate: f.logDate,
      mealType: f.mealType,
      foodName: f.foodName.trim(),
      calories: Math.max(0, Math.round(f.calories!)),
      proteinG: this.nonNegative(f.proteinG!),
      carbsG: this.nonNegative(f.carbsG!),
      fatG: this.nonNegative(f.fatG!),
    };

    this.mealSaving.set(true);
    this.mealError.set(null);

    this.nutritionService
      .updateMeal(f.id, request)
      .pipe(
        catchError(err => {
          this.mealError.set(err?.error?.message ?? 'Failed to update meal.');
          return of(null);
        }),
        finalize(() => this.mealSaving.set(false))
      )
      .subscribe(meal => {
        if (!meal) return;
        this.closeMealModal();
        this.loadSummary();
      });
  }

  suggestPlanFromProfile(): void {
    this.suggestLoading.set(true);
    this.nutritionService.getSuggestedPlan()
      .pipe(
        catchError(err => {
          this.messageService.error(err?.error?.message ?? 'Could not generate plan.');
          return of(null);
        }),
        finalize(() => this.suggestLoading.set(false))
      )
      .subscribe(suggestion => {
        if (!suggestion) return;
        this.planForm.set({
          caloriesTarget: suggestion.caloriesTarget,
          proteinTargetG: suggestion.proteinTargetG,
          carbsTargetG: suggestion.carbsTargetG,
          fatTargetG: suggestion.fatTargetG,
          effectiveFrom: this.planForm().effectiveFrom,
        });
        this.planError.set(null);
        this.messageService.success('Targets generated from your profile. Review and save.');
      });
  }

  deleteMeal(meal: Meal): void {
    const ok = window.confirm(`Delete "${meal.foodName}"? This cannot be undone.`);
    if (!ok) return;

    this.nutritionService.deleteMeal(meal.id).subscribe({
      next: () => this.loadSummary(),
      error: () => {
        this.loadSummary();
      },
    });
  }

  mealTypeLabel(value: MealType): string {
    return this.mealTypes.find(t => t.value === value)?.label ?? value;
  }

  formatTime(isoDateTime: string): string {
    const d = new Date(isoDateTime);
    return d.toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit', hour12: false });
  }

  progressClamped(pct: number | null): number {
    if (pct == null) return 0;
    return Math.max(0, Math.min(100, pct));
  }

  private todayIso(): string {
    const d = new Date();
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private guessMealTypeForNow(): MealType {
    const h = new Date().getHours();
    if (h < 10) return 'BREAKFAST';
    if (h < 14) return 'LUNCH';
    if (h < 17) return 'SNACK';
    if (h < 21) return 'DINNER';
    return 'SNACK';
  }

  private shortFoodName(res: MealEstimateResponse): string {
    if (res.items && res.items.length > 0) {
      const names = res.items.map(i => i.name).filter(Boolean);
      if (names.length > 0) return names.join(', ').slice(0, 80);
    }
    return res.query.slice(0, 80);
  }

  private nonNegative(value: number): number {
    return Number.isFinite(value) && value >= 0 ? Math.round(value * 10) / 10 : 0;
  }

  private draftIsValid(d: EstimateDraft): boolean {
    return (
      !!d.foodName?.trim() &&
      d.calories >= 0 &&
      d.proteinG >= 0 &&
      d.carbsG >= 0 &&
      d.fatG >= 0
    );
  }

  private planFormIsValid(f: PlanForm): boolean {
    return (
      f.caloriesTarget != null &&
      f.caloriesTarget >= 1000 &&
      f.proteinTargetG != null &&
      f.proteinTargetG >= 0 &&
      f.carbsTargetG != null &&
      f.carbsTargetG >= 0 &&
      f.fatTargetG != null &&
      f.fatTargetG >= 0 &&
      !!f.effectiveFrom
    );
  }

  private mealFormIsValid(f: MealForm): boolean {
    return (
      !!f.foodName?.trim() &&
      f.calories != null &&
      f.calories >= 0 &&
      f.proteinG != null &&
      f.proteinG >= 0 &&
      f.carbsG != null &&
      f.carbsG >= 0 &&
      f.fatG != null &&
      f.fatG >= 0
    );
  }

  private emptyPlanForm(): PlanForm {
    return {
      caloriesTarget: null,
      proteinTargetG: null,
      carbsTargetG: null,
      fatTargetG: null,
      effectiveFrom: this.todayIso(),
    };
  }

  private loadFavorites(): void {
    this.nutritionService.getFavorites().subscribe({
      next: list => this.favorites.set(list),
      error: () => this.favorites.set([]),
    });
  }

  toggleFavoriteFromMeal(meal: Meal): void {
    const alreadyFav = this.favorites().find(
      f => f.foodName.toLowerCase() === meal.foodName.toLowerCase()
    );
    if (alreadyFav) {
      this.removeFavorite(alreadyFav);
      return;
    }

    this.nutritionService
      .addFavorite({
        foodName: meal.foodName,
        calories: meal.calories,
        proteinG: meal.proteinG,
        carbsG: meal.carbsG,
        fatG: meal.fatG,
      })
      .pipe(
        catchError(err => {
          this.messageService.error(err?.error?.message ?? 'Could not save favorite.');
          return of(null);
        })
      )
      .subscribe(fav => {
        if (fav) this.favorites.update(list => [fav, ...list]);
      });
  }

  useFavorite(fav: FavoriteMeal): void {
    this.estimateError.set(null);
    this.estimateQuery.set('');
    this.estimateDraft.set({
      query: fav.foodName,
      foodName: fav.foodName,
      calories: fav.calories,
      proteinG: fav.proteinG,
      carbsG: fav.carbsG,
      fatG: fav.fatG,
      mealType: this.guessMealTypeForNow(),
    });
  }

  removeFavorite(fav: FavoriteMeal): void {
    this.nutritionService.deleteFavorite(fav.id).subscribe({
      next: () => this.favorites.update(list => list.filter(f => f.id !== fav.id)),
    });
  }

  isFavorited(meal: Meal): boolean {
    return this.favorites().some(
      f => f.foodName.toLowerCase() === meal.foodName.toLowerCase()
    );
  }
}