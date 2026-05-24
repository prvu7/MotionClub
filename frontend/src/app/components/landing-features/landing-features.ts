import { Component } from '@angular/core';
import { FeatureCard } from '../feature-card/feature-card';
import { McRevealDirective } from '../../directives/mc-reveal.directive';

interface Feature {
  icon: string;
  title: string;
  description: string;
}

@Component({
  selector: 'app-landing-features',
  standalone: true,
  imports: [FeatureCard, McRevealDirective],
  templateUrl: './landing-features.html',
  styleUrl: './landing-features.scss',
})
export class LandingFeatures {
  readonly features: Feature[] = [
    {
      icon: 'ti-calendar-event',
      title: 'Plan & sync',
      description: 'Map out your training week and import every run from Strava automatically.',
    },
    {
      icon: 'ti-chart-line',
      title: 'Training analytics',
      description: 'Volume trends, pace over weeks, run-type breakdowns, and a heatmap of every day you moved.',
    },
    {
      icon: 'ti-activity-heartbeat',
      title: 'Sleep - Nutrition - Recovery',
      description: 'Focus on the three pillars of performance in the life of a runner.',
    },
  ];
}
