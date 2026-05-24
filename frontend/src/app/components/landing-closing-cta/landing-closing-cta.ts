import { Component, output } from '@angular/core';
import { McRevealDirective } from '../../directives/mc-reveal.directive';

@Component({
  selector: 'app-landing-closing-cta',
  standalone: true,
  imports: [McRevealDirective],
  templateUrl: './landing-closing-cta.html',
})
export class LandingClosingCta {
  readonly ctaClicked = output<void>();
}