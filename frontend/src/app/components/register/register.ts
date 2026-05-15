import { Component, AfterViewInit, ViewChild, ElementRef, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../services/auth.service';
import { GoogleAuth } from '../../services/google-auth.service';
import { CommonModule } from '@angular/common';
import { startWith } from 'rxjs';

interface PasswordStrength {
  score: 0 | 1 | 2 | 3 | 4;    
  label: '' | 'Too weak' | 'Weak' | 'Okay' | 'Strong';
  barClass: string;
  labelClass: string;
}

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, CommonModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export class Register implements AfterViewInit {
  @ViewChild('googleButtonHost') googleButtonHost!: ElementRef<HTMLDivElement>;

  private readonly destroyRef = inject(DestroyRef);

  registerForm: FormGroup;
  errorMessage = signal('');
  isLoading = signal(false);
  private readonly passwordValue;

  readonly passwordStrength = computed<PasswordStrength>(() =>
    this.computeStrength(this.passwordValue() ?? '')
  );

  constructor(
    private fb: FormBuilder,
    private authService: Auth,
    private googleAuth: GoogleAuth,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]]
    });

    const pwdControl = this.registerForm.get('password')!;
    this.passwordValue = toSignal(
      pwdControl.valueChanges.pipe(startWith(pwdControl.value)),
      { initialValue: '' }
    );
  }

  ngAfterViewInit(): void {
    this.googleAuth.renderButton(this.googleButtonHost.nativeElement);

    this.googleAuth.credentials$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(idToken => this.handleGoogleLogin(idToken));
  }

  onSubmit(): void {
    if (!this.registerForm.valid) {
      this.registerForm.markAllAsTouched();
      this.errorMessage.set('Please fill in all required fields correctly.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');

    this.authService.register(this.registerForm.value)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isLoading.set(false);
          this.router.navigate(['/dashboard'], { replaceUrl: true });
        },
        error: (err: HttpErrorResponse) => {
          this.errorMessage.set(this.mapRegisterError(err));
          this.isLoading.set(false);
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

  private mapRegisterError(err: HttpErrorResponse): string {
    switch (err.status) {
      case 0:    return 'Cannot reach the server. Check your internet connection.';
      case 409:  return 'An account with this email already exists.';
      case 400: {
        const msg = (err.error?.error ?? '').toString().toLowerCase();
        if (msg.includes('already in use')) return 'An account with this email already exists.';
        return 'Please check your details and try again.';
      }
      case 429:  return 'Too many attempts. Please wait a moment and try again.';
      default:
        if (err.status >= 500) return 'Server error. Please try again shortly.';
        return 'Registration failed. Please try again.';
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

  private computeStrength(password: string): PasswordStrength {
    if (!password) {
      return { score: 0, label: '', barClass: 'bg-transparent', labelClass: 'text-gray-400' };
    }

    let raw = 0;
    if (password.length >= 8)  raw++;
    if (password.length >= 12) raw++;
    if (/\d/.test(password))   raw++;
    if (/[a-z]/.test(password) && /[A-Z]/.test(password)) raw++;
    if (/[^A-Za-z0-9]/.test(password)) raw++;

    const score = Math.min(raw, 4) as 0 | 1 | 2 | 3 | 4;

    const presets = [
      { label: 'Too weak' as const, barClass: 'bg-red-500',    labelClass: 'text-red-500' },
      { label: 'Too weak' as const, barClass: 'bg-red-500',    labelClass: 'text-red-500' },
      { label: 'Weak'     as const, barClass: 'bg-orange-500', labelClass: 'text-orange-500' },
      { label: 'Okay'     as const, barClass: 'bg-yellow-500', labelClass: 'text-yellow-600' },
      { label: 'Strong'   as const, barClass: 'bg-green-500',  labelClass: 'text-green-600' },
    ];
    return { score, ...presets[score] };
  }
}