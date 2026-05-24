import { Directive, ElementRef, HostListener, inject } from '@angular/core';

@Directive({
  selector: '[mcSpotlight]',
  standalone: true,
})
export class McSpotlightDirective {
  private readonly el = inject(ElementRef<HTMLElement>);

  @HostListener('mousemove', ['$event'])
  onMouseMove(event: MouseEvent): void {
    const host = this.el.nativeElement;
    const rect = host.getBoundingClientRect();
    const x = ((event.clientX - rect.left) / rect.width) * 100;
    const y = ((event.clientY - rect.top) / rect.height) * 100;
    host.style.setProperty('--mx', `${x}%`);
    host.style.setProperty('--my', `${y}%`);
  }
}