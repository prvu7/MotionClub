import { Component, HostListener, output, signal } from '@angular/core';

@Component({
  selector: 'app-landing-nav',
  imports: [],
  templateUrl: './landing-nav.html',
  styleUrl: './landing-nav.scss',
})
export class LandingNav {
  readonly loginClicked = output<void>();
  readonly signupClicked = output<void>();
 
  readonly scrolled = signal(false);
 
  @HostListener('window:scroll')
  onScroll(): void {
    this.scrolled.set(window.scrollY > 8);
  }
}
