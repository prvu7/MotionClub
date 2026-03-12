import { Routes } from '@angular/router';
import { Login } from "./components/login/login";
import { Register } from './components/register/register';
import { authGuard } from './guards/auth-guard';
import { Dashboard } from './components/dashboard/dashboard';

export const routes: Routes = [
    { path: '', redirectTo: '/login', pathMatch: 'full' },
    { path: 'login', component: Login },
    { path: 'register', component: Register },
    { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
    { path: '**', redirectTo: '/login' }
];
