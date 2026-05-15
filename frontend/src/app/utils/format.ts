export function formatDistance(distanceM: number | null | undefined): string {
  if (distanceM == null) return '—';
  const km = distanceM / 1000;
  // 1 decimal unless it's a whole number
  return Number.isInteger(km) ? `${km} km` : `${km.toFixed(1)} km`;
}

export function formatPace(secondsPerKm: number | null | undefined): string {
  if (secondsPerKm == null) return '—';
  const min = Math.floor(secondsPerKm / 60);
  const sec = secondsPerKm % 60;
  return `${min}:${sec.toString().padStart(2, '0')} /km`;
}

export function formatDurationMinutes(durationSeconds: number | null | undefined): number {
  if (durationSeconds == null) return 0;
  return Math.round(durationSeconds / 60);
}

export function formatSleepDuration(minutes: number | null | undefined): string {
  if (minutes == null) return '—';
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}h ${m}m`;
}

export function sleepQualityLabel(score: number): string {
  if (score >= 85) return 'Great';
  if (score >= 70) return 'Good';
  if (score >= 50) return 'Fair';
  return 'Poor';
}

export function formatDayShort(isoDate: string): string {
  const d = new Date(isoDate);
  return d.toLocaleDateString('en-US', { weekday: 'short' });
}

export function mondayBasedWeekdayIndex(isoDate: string): number {
  const d = new Date(isoDate);
  return (d.getDay() + 6) % 7;
}

export function todayIso(): string {
  const d = new Date();
  const y = d.getFullYear();
  const m = (d.getMonth() + 1).toString().padStart(2, '0');
  const day = d.getDate().toString().padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function runTypeLabel(runType: string): string {
  const map: Record<string, string> = {
    EASY: 'Easy run',
    TEMPO: 'Tempo run',
    INTERVAL: 'Interval',
    LONG: 'Long run',
    RECOVERY: 'Recovery jog',
    RACE: 'Race',
  };
  return map[runType] ?? runType;
}