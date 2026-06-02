import { Routes, Router } from '@angular/router';
import { inject } from '@angular/core';
import { Landing } from './components/landing/landing';
import { authGuard } from './guards/auth-guard';
import { Navbar } from './components/navbar/navbar';
import { Profile } from './components/profile/profile';
import { Training } from './components/training/training';
import { Nutrition } from './components/nutrition/nutrition';
import { SleepPage } from './components/sleep/sleep';
import { StreaksPage } from './components/streak/streak';
import { DosePage } from './components/dose/dose';
import { AnalyticsPage } from './components/analytics/analytics';
import { RecoveryPage } from './components/recovery/recovery';
import { StravaCallback } from './components/strava-callback/strava-callback';
import { ActivitiesPage } from './components/activities-page/activities-page';

export const routes: Routes = [
    { path: '', component: Landing, pathMatch: 'full' },
    {
        path: 'login',
        pathMatch: 'full',
        redirectTo: () => inject(Router).createUrlTree(['/'], { queryParams: { auth: 'login' } }),
    },
    {
        path: 'register',
        pathMatch: 'full',
        redirectTo: () => inject(Router).createUrlTree(['/'], { queryParams: { auth: 'register' } }),
    },
    { path: 'strava/callback', component: StravaCallback, canActivate: [authGuard] },
    {
        path: '',
        component: Navbar,
        canActivate: [authGuard],
        children: [
            { path: 'training', component: Training },
            { path: 'activities', component: ActivitiesPage },
            { path: 'nutrition', component: Nutrition },
            { path: 'sleep', component: SleepPage },
            { path: 'dose', component: DosePage },
            { path: 'analytics', component: AnalyticsPage },
            { path: 'profile', component: Profile },
            { path: 'streaks', component: StreaksPage },
            { path: 'recovery', component: RecoveryPage },
        ]
    },
    {path: '**', redirectTo: '' }
];
