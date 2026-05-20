import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, of } from 'rxjs';
import { StravaService } from '../../services/strava.service';

@Component({
  selector: 'app-strava-callback',
  imports: [CommonModule],
  templateUrl: './strava-callback.html',
})
export class StravaCallback implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly stravaService = inject(StravaService);

  protected readonly state = signal<'exchanging' | 'denied' | 'failed'>('exchanging');
  protected readonly errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const error = params.get('error');
    const code = params.get('code');

    if (error) {
      this.state.set('denied');
      this.errorMessage.set(error === 'access_denied'
        ? 'You declined to grant access to Strava.'
        : `Strava returned an error: ${error}`);
      return;
    }

    if (!code) {
      this.state.set('failed');
      this.errorMessage.set('Missing authorization code in the callback URL.');
      return;
    }

    this.stravaService.exchangeCode(code)
      .pipe(
        catchError(e => {
          this.state.set('failed');
          this.errorMessage.set(this.extractError(e, 'Could not complete the Strava connection.'));
          return of(null);
        }),
      )
      .subscribe(result => {
        if (result === null) return;
        this.router.navigate(['/training'], { replaceUrl: true });
      });
  }

  protected goBackToTraining(): void {
    this.router.navigate(['/training'], { replaceUrl: true });
  }

  private extractError(e: any, fallback: string): string {
    const msg = e?.error?.message ?? e?.error;
    if (typeof msg === 'string' && msg.length > 0 && msg.length < 200) return msg;
    return fallback;
  }
}