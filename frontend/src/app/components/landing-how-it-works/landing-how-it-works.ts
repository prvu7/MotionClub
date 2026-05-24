import { Component } from '@angular/core';
import { McRevealDirective } from '../../directives/mc-reveal.directive';

interface Step {
  num: string;
  title: string;
  description: string;
}

@Component({
  selector: 'app-landing-how-it-works',
  standalone: true,
  imports: [McRevealDirective],
  templateUrl: './landing-how-it-works.html',
})
export class LandingHowItWorks {
  readonly steps: Step[] = [
    {
      num: '01',
      title: 'Connect Strava',
      description: 'Import your full history in seconds. New runs sync automatically.',
    },
    {
      num: '02',
      title: 'Plan your week',
      description: 'Drop planned runs onto the calendar. Adjust as life happens.',
    },
    {
      num: '03',
      title: 'See what\'s working',
      description: 'Charts, readiness, streaks. Your data, told back to you in a way you can actually use.',
    },
  ];
}