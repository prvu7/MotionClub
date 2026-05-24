import { Component, output } from '@angular/core';

@Component({
  selector: 'app-landing-hero',
  imports: [],
  templateUrl: './landing-hero.html',
  styleUrl: './landing-hero.scss',
})
export class LandingHero {
  readonly primaryClicked = output<void>();
  readonly secondaryClicked = output<void>();
}
