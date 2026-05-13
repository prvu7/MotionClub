import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  protected readonly userName = signal('George');
  protected readonly readiness = signal({
    score: 82,
    status: 'Ready to train',
    effort: 84,
    nutrition: 78,
    recovery: 85,
  });

  protected readonly todaysWorkout = signal({
    runType: 'Easy run',
    distance: '8 km',
    durationMinutes: 45,
    avgPace: '5:45 /km',
    caloriesBurned: 462, 
    routeName: 'Tractorul Park Loop',
  });

  protected readonly nutrition = signal({
    caloriesConsumed: 1840,
    caloriesGoal: 2640,
    protein: { value: 98,  goal: 150 },
    carbs:   { value: 220, goal: 330 },
    fat:     { value: 52,  goal: 80  },
    mealsLogged: 3,
  });

  protected readonly sleep = signal({
    durationLabel: '7h 42m',
    qualityScore: 88,
    qualityLabel: 'Great',
    bars: [55, 75, 45, 65, 60, 80, 90],
    today: 6,
  });

  protected readonly recentActivities = signal([
    { type: 'Long run',     icon: 'ti-run',  color: 'cool',         day: 'Sat', distance: '12 km', pace: '5:24/km' },
    { type: 'Tempo run',    icon: 'ti-bolt', color: 'accent',       day: 'Wed', distance: '9 km',  pace: '4:38/km' },
    { type: 'Easy run',     icon: 'ti-walk', color: 'accent-soft',  day: 'Tue', distance: '5 km',  pace: '5:48/km' },
    { type: 'Recovery jog', icon: 'ti-walk', color: 'accent-soft',  day: 'Mon', distance: '6 km',  pace: '6:02/km' },
  ]);

  protected readonly READINESS_CIRCUMFERENCE = 2 * Math.PI * 56;
  protected readonly NUTRITION_CIRCUMFERENCE = 2 * Math.PI * 44;

  readinessDash(): string {
    const r = this.readiness();
    const filled = (r.score / 100) * this.READINESS_CIRCUMFERENCE;
    return `${filled} ${this.READINESS_CIRCUMFERENCE}`;
  }

  nutritionDash(): string {
    const n = this.nutrition();
    const ratio = Math.min(n.caloriesConsumed / n.caloriesGoal, 1);
    const filled = ratio * this.NUTRITION_CIRCUMFERENCE;
    return `${filled} ${this.NUTRITION_CIRCUMFERENCE}`;
  }

  pct(value: number, goal: number): number {
    return Math.min(Math.round((value / goal) * 100), 100);
  }

  activityBg(color: string): string {
    const map: Record<string, string> = {
      'accent':      'rgba(255, 122, 26, 0.13)',
      'accent-soft': 'rgba(255, 154, 77, 0.13)',
      'cool':        'rgba(123, 140, 255, 0.13)',
    };
    return map[color] ?? 'rgba(255, 255, 255, 0.06)';
  }

  activityText(color: string): string {
    const map: Record<string, string> = {
      'accent':      '#FF7A1A',
      'accent-soft': '#FF9A4D',
      'cool':        '#7B8CFF',
    };
    return map[color] ?? '#FFFFFF';
  }
}
