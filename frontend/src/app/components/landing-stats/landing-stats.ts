import { Component } from '@angular/core';
import { McRevealDirective } from '../../directives/mc-reveal.directive';

interface Stat {
  value: string;
  label: string;
}

@Component({
  selector: 'app-landing-stats',
  standalone: true,
  imports: [McRevealDirective],
  templateUrl: './landing-stats.html',
})
export class LandingStats {
  readonly stats: Stat[] = [
    { value: '7',  label: 'dimensions of training tracked' },
    { value: '4',  label: 'hormones in the D.O.S.E. system' },
    { value: '∞',  label: 'Strava history imported' },
    { value: '1',  label: 'place for all of it' },
  ];
}