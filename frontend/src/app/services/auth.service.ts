import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest, RegisterRequest, JwtResponse, GoogleAuthRequest, User, UserRole } from '../models/auth.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class Auth {

  private readonly http = inject(HttpClient);

  private readonly API_URL = `${environment.apiUrl}/auth`;
  private readonly TOKEN_KEY = 'auth-token';
  private readonly USER_KEY = 'auth-user';
  private readonly _currentUser = signal<User | null>(this.readUserFromStorage());
  readonly currentUser = this._currentUser.asReadonly();

  constructor() {
    if (this._currentUser() && !this.isLoggedIn()) {
      this._currentUser.set(null);
    }
  }

  register(data: RegisterRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/register`, data).pipe(
      tap(response => this.handleAuthSuccess(response))
    );
  }

  login(data: LoginRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.API_URL}/login`, data).pipe(
      tap(response => this.handleAuthSuccess(response))
    );
  }

  loginWithGoogle(idToken: string): Observable<JwtResponse> {
    const body: GoogleAuthRequest = { idToken };
    return this.http.post<JwtResponse>(`${this.API_URL}/google`, body).pipe(
      tap(response => this.handleAuthSuccess(response))
    );
  }

  getToken(): string | null {
    return window.localStorage.getItem(this.TOKEN_KEY);
  }

  getUser(): User | null {
    return this._currentUser();
  }

  updateUser(partial: Partial<User>): void {
    const current = this._currentUser();
    if (!current) return;
    const merged = { ...current, ...partial };
    this.saveUser(merged);
    this._currentUser.set(merged);
  }

  logout(): void {
    window.localStorage.removeItem(this.TOKEN_KEY);
    window.localStorage.removeItem(this.USER_KEY);
    this._currentUser.set(null);
  }

  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;
    if (this.isTokenExpired(token)) {
      this.logout();
      return false;
    }
    return true;
  }

  private handleAuthSuccess(response: JwtResponse): void {
    const user = this.toUser(response);
    this.saveToken(response.token);
    this.saveUser(user);
    this._currentUser.set(user);
  }

  private saveToken(token: string): void {
    window.localStorage.setItem(this.TOKEN_KEY, token);
  }

  private saveUser(user: User): void {
    window.localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }

  private readUserFromStorage(): User | null {
    const raw = window.localStorage.getItem(this.USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }

  private toUser(response: JwtResponse): User {
    const { token, type, ...userData } = response;
    
    return {
        ...userData,
        role: userData.role as UserRole
    };
  }

  private isTokenExpired(token: string): boolean {
    try {
      const payloadBase64 = token.split('.')[1];
      if (!payloadBase64) return true;
      const base64 = payloadBase64.replace(/-/g, '+').replace(/_/g, '/');
      const payload = JSON.parse(atob(base64)) as { exp?: number };
      if (typeof payload.exp !== 'number') return false;
      const nowSeconds = Math.floor(Date.now() / 1000);
      return payload.exp < nowSeconds;
    } catch {
      return true;
    }
  }
}
