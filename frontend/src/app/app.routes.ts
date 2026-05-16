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
import { Analytics } from './components/analytics/analytics';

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
            { path: 'analytics', component: Analytics },
            { path: 'profile', component: Profile },
        ]
    },
    {path: '**', redirectTo: '/login' }
];
