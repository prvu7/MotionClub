import { Component, AfterViewInit, ViewChild, ElementRef, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Auth } from '../../services/auth.service';
import { GoogleAuth } from '../../services/google-auth.service';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [
    CommonModule,ReactiveFormsModule, RouterLink
  ],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements AfterViewInit {
  @ViewChild('googleButtonHost') googleButtonHost!: ElementRef<HTMLDivElement>;

  private readonly destroyRef = inject(DestroyRef);
  loginForm: FormGroup;
  errorMessage = signal('');
  isLoading = signal(false);
  showPassword = signal(false);

  constructor(
    private fb: FormBuilder,
    private authService: Auth,
    private googleAuth: GoogleAuth,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    this.googleAuth.renderButton(this.googleButtonHost.nativeElement);

    this.googleAuth.credentials$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(idToken => this.handleGoogleLogin(idToken));
  }

  onSubmit(): void {
    if (!this.loginForm.valid) {
      this.loginForm.markAllAsTouched();
      this.errorMessage.set('Please fill in all required fields correctly.');
      return;
    }
 
    this.isLoading.set(true);
    this.errorMessage.set('');
 
    this.authService.login(this.loginForm.value)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isLoading.set(false);
          this.router.navigate(['/dashboard'], { replaceUrl: true });
        },
        error: (err: HttpErrorResponse) => {
          this.errorMessage.set(this.mapLoginError(err));
          this.isLoading.set(false);
          this.loginForm.get('password')?.reset();
        }
      });
  }

  private handleGoogleLogin(idToken: string): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
 
    this.authService.loginWithGoogle(idToken)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isLoading.set(false);
          this.router.navigate(['/dashboard'], { replaceUrl: true });
        },
        error: (err: HttpErrorResponse) => {
          this.errorMessage.set(this.mapGoogleError(err));
          this.isLoading.set(false);
        }
      });
  }

  private mapLoginError(err: HttpErrorResponse): string {
    switch (err.status) {
      case 0:    return 'Cannot reach the server. Check your internet connection.';
      case 400:  return 'Invalid email or password format.';
      case 401:
      case 403:  return 'Incorrect email or password.';
      case 429:  return 'Too many attempts. Please wait a moment and try again.';
      default:
        if (err.status >= 500) return 'Server error. Please try again shortly.';
        return 'Something went wrong. Please try again.';
    }
  }

  private mapGoogleError(err: HttpErrorResponse): string {
    switch (err.status) {
      case 0:   return 'Cannot reach the server. Check your internet connection.';
      case 401:
      case 403: return 'Google sign-in was rejected. Please try again.';
      default:
        if (err.status >= 500) return 'Server error. Please try again shortly.';
        return 'Google sign-in failed. Please try again.';
    }
  }
}