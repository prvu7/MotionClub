import { Component, AfterViewInit, ViewChild, ElementRef, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Auth } from '../../services/auth';
import { GoogleAuth } from '../../services/google-auth';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-login',
  imports: [
    CommonModule,
    ReactiveFormsModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements AfterViewInit, OnDestroy {
  @ViewChild('googleButtonHost') googleButtonHost!: ElementRef<HTMLDivElement>;

  loginForm: FormGroup;
  errorMessage: string = '';
  isLoading: boolean = false;

  private googleSub?: Subscription;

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

    this.googleSub = this.googleAuth.credentials$.subscribe(idToken => {
      this.handleGoogleLogin(idToken);
    });
  }

  ngOnDestroy(): void {
    this.googleSub?.unsubscribe();
  }

  onSubmit(): void {
    if (this.loginForm.valid) {
      this.isLoading = true;
      this.errorMessage = '';

      this.authService.login(this.loginForm.value).subscribe({
        next: (response) => {
          console.log('Success! Token received: ', response.token);
          this.isLoading = false;
          this.router.navigate(['/dashboard']);
        },
        error: (err) => {
          console.error('Login failed: ', err);
          this.errorMessage = 'Login failed. Please check your credentials and try again.';
          this.isLoading = false;
          this.loginForm.get('password')?.reset();
        }
      });
    } else {
      this.loginForm.markAllAsTouched();
      this.errorMessage = 'Please fill in all required fields correctly.';
    }
  }

  private handleGoogleLogin(idToken: string): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.authService.loginWithGoogle(idToken).subscribe({
      next: (response) => {
        console.log('Google login success! Token received: ', response.token);
        this.isLoading = false;
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        console.error('Google login failed: ', err);
        this.errorMessage = 'Google sign-in failed. Please try again.';
        this.isLoading = false;
      }
    });
  }
}