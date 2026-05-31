export interface Streak {
  currentStreak: number;
  longestStreak: number;
  totalPerfectDays: number;
  lastPerfectDate: string | null;
  trainingLogged: boolean;
  nutritionLogged: boolean;
  sleepLogged: boolean;
  doseLogged: boolean;
  restDay: boolean;
  isTodayCompleted: boolean;
}

export interface StreakCalendarDay {
  date: string;
  loggedCount: number;
  isPerfect: boolean;
  isRestDay: boolean;
}