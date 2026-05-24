import { Component, input } from '@angular/core';
import { McSpotlightDirective } from '../../directives/mc-spotlight.directive';

@Component({
  selector: 'app-feature-card',
  standalone: true,
  imports: [McSpotlightDirective],
  templateUrl: './feature-card.html',
  styleUrl: './feature-card.scss',
})
export class FeatureCard {
  readonly icon = input.required<string>();
  readonly title = input.required<string>();
  readonly description = input.required<string>();
}
