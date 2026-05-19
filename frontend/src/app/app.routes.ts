import { Routes } from '@angular/router';
import { Login } from "./components/login/login";
import { Register } from './components/register/register';
import { authGuard } from './guards/auth-guard';
import { Dashboard } from './components/dashboard/dashboard';
import { Navbar } from './components/navbar/navbar';
import { Profile } from './components/profile/profile';
import { Training } from './components/training/training';
import { Nutrition } from './components/nutrition/nutrition';
import { SleepPage } from './components/sleep/sleep';
import { StreaksPage } from './components/streak/streak';
import { DosePage } from './components/dose/dose';
import { Analytics } from './components/analytics/analytics';
import { Recovery } from './components/recovery/recovery';

export const routes: Routes = [
    { path: '', redirectTo: '/login', pathMatch: 'full' },
    { path: 'login', component: Login },
    { path: 'register', component: Register },
    {
        path: '',
        component: Navbar,
        canActivate: [authGuard],
        children: [
            { path: 'dashboard', component: Dashboard },
            { path: 'training', component: Training },
            { path: 'nutrition', component: Nutrition },
            { path: 'sleep', component: SleepPage },
            { path: 'dose', component: DosePage },
            { path: 'analytics', component: Analytics },
            { path: 'profile', component: Profile },
            { path: 'streaks', component: StreaksPage },
            { path: 'recovery', component: Recovery },
        ]
    },
    {path: '**', redirectTo: '/login' }
];
