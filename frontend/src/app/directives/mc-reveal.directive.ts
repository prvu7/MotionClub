import { Directive, ElementRef, Input, OnDestroy, OnInit, inject } from '@angular/core';

@Directive({
  selector: '[mcReveal]',
  standalone: true,
})
export class McRevealDirective implements OnInit, OnDestroy {
  @Input('mcReveal') delayMs: number | string = 0;

  private readonly el = inject(ElementRef<HTMLElement>);
  private observer?: IntersectionObserver;

  ngOnInit(): void {
    const host = this.el.nativeElement;

    host.classList.add('mc-reveal');

    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reducedMotion) {
      host.classList.add('mc-reveal--visible');
      return;
    }

    const delay = Number(this.delayMs) || 0;
    if (delay > 0) {
      host.style.transitionDelay = `${delay}ms`;
    }

    this.observer = new IntersectionObserver(
      entries => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            host.classList.add('mc-reveal--visible');
            this.observer?.disconnect();
          }
        }
      },
      { threshold: 0.15 }
    );

    this.observer.observe(host);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}