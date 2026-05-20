export function parseUtcDate(iso: string): Date {
  if (!iso) return new Date(NaN);
  if (/[zZ]$|[+-]\d{2}:?\d{2}$/.test(iso)) {
    return new Date(iso);
  }
  return new Date(iso + 'Z');
}