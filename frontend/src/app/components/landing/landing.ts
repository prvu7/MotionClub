import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Auth } from '../../services/auth.service';
import { LandingNav } from '../landing-nav/landing-nav';
import { LandingHero } from '../landing-hero/landing-hero';
import { LandingStravaStrip } from '../landing-strava-strip/landing-strava-strip';
import { LandingFeatures } from '../landing-features/landing-features';
import { LandingHowItWorks } from '../landing-how-it-works/landing-how-it-works';
import { LandingStats } from '../landing-stats/landing-stats';
import { LandingClosingCta } from '../landing-closing-cta/landing-closing-cta';
import { LandingFooter } from '../landing-footer/landing-footer';
import { ModalShell } from '../modal-shell/modal-shell';
import { Login } from '../login/login';
import { Register } from '../register/register';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [ LandingNav, LandingHero, LandingStravaStrip, LandingFeatures, LandingHowItWorks, LandingStats, LandingClosingCta, LandingFooter, ModalShell, Login, Register],
  templateUrl: './landing.html',
})
export class Landing implements OnInit {
  private readonly authService = inject(Auth);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly loginModalOpen = signal(false);
  readonly registerModalOpen = signal(false);

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/training'], { replaceUrl: true });
      return;
    }

    const auth = this.route.snapshot.queryParamMap.get('auth');
    if (auth === 'login')    this.loginModalOpen.set(true);
    if (auth === 'register') this.registerModalOpen.set(true);
  }

  openLogin(): void {
    this.registerModalOpen.set(false);
    this.loginModalOpen.set(true);
  }

  openRegister(): void {
    this.loginModalOpen.set(false);
    this.registerModalOpen.set(true);
  }

  closeLogin(): void {
    this.loginModalOpen.set(false);
    this.clearAuthQueryParam();
  }

  closeRegister(): void {
    this.registerModalOpen.set(false);
    this.clearAuthQueryParam();
  }

  private clearAuthQueryParam(): void {
    if (this.route.snapshot.queryParamMap.has('auth')) {
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { auth: null },
        queryParamsHandling: 'merge',
        replaceUrl: true,
      });
    }
  }
}