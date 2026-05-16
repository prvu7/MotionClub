import { Component, ElementRef, EventEmitter, HostListener, Input, Output, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';

interface CalendarCell {
  iso: string;
  day: number;
  inMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
  isDisabled: boolean;
}

@Component({
  selector: 'app-date-picker',
  imports: [CommonModule],
  templateUrl: './date-picker.html',
  styleUrl: './date-picker.scss',
})
export class DatePicker {
  private readonly hostRef = inject(ElementRef<HTMLElement>);

  @Input({ required: true }) set value(v: string) {
    this._value.set(v);
    this.viewMonth.set(this.monthStart(v));
  }
  get value(): string {
    return this._value();
  }
  private readonly _value = signal<string>(this.todayIso());

  @Input() max: string | null = null;

  @Input() align: 'left' | 'right' = 'right';

  @Output() valueChange = new EventEmitter<string>();

  protected readonly viewMonth = signal<string>(this.monthStart(this.todayIso()));

  protected readonly open = signal(false);

  protected readonly monthLabel = computed(() => {
    const d = new Date(this.viewMonth() + 'T00:00:00');
    return d.toLocaleDateString(undefined, { month: 'long', year: 'numeric' });
  });

  protected readonly buttonLabel = computed(() => {
    const d = new Date(this._value() + 'T00:00:00');
    return d.toLocaleDateString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    });
  });

  protected readonly weekdayHeaders = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];

  protected readonly cells = computed<CalendarCell[]>(() => {
    const first = new Date(this.viewMonth() + 'T00:00:00');
    const year = first.getFullYear();
    const month = first.getMonth();

    const jsDow = first.getDay();
    const startOffset = (jsDow + 6) % 7;

    const gridStart = new Date(year, month, 1 - startOffset);

    const today = this.todayIso();
    const selected = this._value();
    const max = this.max;

    const cells: CalendarCell[] = [];
    for (let i = 0; i < 42; i++) {
      const d = new Date(gridStart);
      d.setDate(gridStart.getDate() + i);
      const iso = this.toIso(d);
      cells.push({
        iso,
        day: d.getDate(),
        inMonth: d.getMonth() === month,
        isToday: iso === today,
        isSelected: iso === selected,
        isDisabled: !!max && iso > max,
      });
    }
    return cells;
  });

  toggle(): void {
    this.open.update(o => !o);
  }

  close(): void {
    this.open.set(false);
  }

  prevMonth(): void {
    this.viewMonth.set(this.shiftMonth(this.viewMonth(), -1));
  }

  nextMonth(): void {
    this.viewMonth.set(this.shiftMonth(this.viewMonth(), +1));
  }

  pick(cell: CalendarCell): void {
    if (cell.isDisabled) return;
    this._value.set(cell.iso);
    this.valueChange.emit(cell.iso);
    this.close();
  }

  goToday(): void {
    const today = this.todayIso();
    if (this.max && today > this.max) return;
    this._value.set(today);
    this.viewMonth.set(this.monthStart(today));
    this.valueChange.emit(today);
    this.close();
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.open()) return;
    const target = event.target as Node;
    if (!this.hostRef.nativeElement.contains(target)) {
      this.close();
    }
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.open()) this.close();
  }

  private todayIso(): string {
    return this.toIso(new Date());
  }

  private toIso(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private monthStart(iso: string): string {
    const d = new Date(iso + 'T00:00:00');
    return this.toIso(new Date(d.getFullYear(), d.getMonth(), 1));
  }

  private shiftMonth(iso: string, delta: number): string {
    const d = new Date(iso + 'T00:00:00');
    return this.toIso(new Date(d.getFullYear(), d.getMonth() + delta, 1));
  }
}