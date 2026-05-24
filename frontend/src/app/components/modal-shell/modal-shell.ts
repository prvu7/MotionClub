import {
  AfterViewInit,
  Component,
  ElementRef,
  HostListener,
  OnDestroy,
  ViewChild,
  effect,
  input,
  output,
} from '@angular/core';

@Component({
  selector: 'app-modal-shell',
  standalone: true,
  templateUrl: './modal-shell.html',
  styleUrl: './modal-shell.scss',
})
export class ModalShell implements AfterViewInit, OnDestroy {
  readonly open = input.required<boolean>();
  readonly labelledBy = input<string | null>(null);
  readonly closed = output<void>();

  @ViewChild('panel') panelRef?: ElementRef<HTMLDivElement>;

  private previouslyFocused: HTMLElement | null = null;

  constructor() {
    effect(() => {
      if (this.open()) {
        this.onOpen();
      } else {
        this.onClose();
      }
    });
  }

  ngAfterViewInit(): void {
    if (this.open()) {
      this.onOpen();
    }
  }

  ngOnDestroy(): void {
    document.body.style.overflow = '';
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) {
      this.closed.emit();
    }
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.open()) {
      this.closed.emit();
    }
  }

  @HostListener('document:keydown.tab', ['$event'])
  onTab(event: Event): void {
    const e = event as KeyboardEvent;
    if (!this.open() || !this.panelRef) return;

    const focusable = this.getFocusableElements();
    if (focusable.length === 0) return;

    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    const active = document.activeElement as HTMLElement | null;

    if (e.shiftKey && active === first) {
      e.preventDefault();
      last.focus();
    } else if (!e.shiftKey && active === last) {
      e.preventDefault();
      first.focus();
    }
  }

  private onOpen(): void {
    this.previouslyFocused = document.activeElement as HTMLElement | null;
    document.body.style.overflow = 'hidden';

    queueMicrotask(() => {
      const focusable = this.getFocusableElements();
      focusable[0]?.focus();
    });
  }

  private onClose(): void {
    document.body.style.overflow = '';
    this.previouslyFocused?.focus();
    this.previouslyFocused = null;
  }

  private getFocusableElements(): HTMLElement[] {
    if (!this.panelRef) return [];
    const selectors = [
      'a[href]',
      'button:not([disabled])',
      'input:not([disabled])',
      'select:not([disabled])',
      'textarea:not([disabled])',
      '[tabindex]:not([tabindex="-1"])',
    ].join(',');
    return Array.from(this.panelRef.nativeElement.querySelectorAll<HTMLElement>(selectors))
      .filter(el => el.offsetParent !== null);
  }
}