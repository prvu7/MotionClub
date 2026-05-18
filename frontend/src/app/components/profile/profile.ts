import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { catchError, EMPTY, finalize, of } from 'rxjs';
import { Auth } from '../../services/auth.service';
import { UserService, UserUpdateRequest } from '../../services/user.service';
import { ExperienceLevel, Gender, RunnerProfileRequest, RunnerProfileResponse, RunnerProfileService } from '../../services/runner-profile.service';

@Component({
  selector: 'app-profile',
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile implements OnInit {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly userService = inject(UserService);
  private readonly profileService = inject(RunnerProfileService);

  protected readonly currentUser = this.auth.currentUser;
  protected readonly userInitials = computed(() => {
    const u = this.currentUser();
    if (!u) return '?';
    const first = u.firstName?.[0] ?? '';
    const last = u.lastName?.[0] ?? '';
    return (first + last).toUpperCase() || '?';
  });

  protected readonly memberSince = signal<string | null>(null);
  protected readonly profileExists = signal(false);

  protected readonly editingPersonal = signal(false);
  protected readonly savingPersonal = signal(false);
  protected personalForm: UserUpdateRequest = { firstName: '', lastName: '' };
  protected personalError = signal<string | null>(null);

  protected readonly editingBody = signal(false);
  protected readonly savingBody = signal(false);
  protected bodyForm: RunnerProfileRequest = this.emptyBodyForm();
  protected bodyError = signal<string | null>(null);

  protected readonly deleteModalOpen = signal(false);
  protected readonly deletingAccount = signal(false);
  protected deleteConfirmInput = signal('');
  protected deleteError = signal<string | null>(null);

  protected readonly deleteConfirmed = computed(() => {
    const expected = this.currentUser()?.email ?? '';
    return expected.length > 0 && this.deleteConfirmInput() === expected;
  });

  protected readonly genderOptions: { value: Gender; label: string }[] = [
    { value: 'MALE', label: 'Male' },
    { value: 'FEMALE', label: 'Female' },
    { value: 'PREFER_NOT_TO_SAY', label: 'Prefer not to say' },
  ];

  protected readonly experienceOptions: { value: ExperienceLevel; label: string }[] = [
    { value: 'BEGINNER', label: 'Beginner' },
    { value: 'INTERMEDIATE', label: 'Intermediate' },
    { value: 'ADVANCED', label: 'Advanced' },
    { value: 'ELITE', label: 'Elite' },
  ];

  ngOnInit(): void {
    this.loadUser();
    this.loadProfile();
  }

  private loadUser(): void {
    this.userService.getMe()
      .pipe(catchError(() => of(null)))
      .subscribe(user => {
        if (user) {
          this.memberSince.set(user.createdAt ?? null);
          this.auth.updateUser(user);
          this.personalForm = {
            firstName: user.firstName,
            lastName: user.lastName,
          };
        }
      });
  }

  private loadProfile(): void {
    this.profileService.getMe()
      .pipe(
        catchError(err => {
          if (err?.status === 404) {
            this.profileExists.set(false);
            return of(null);
          }
          return of(null);
        })
      )
      .subscribe(profile => {
        if (profile) {
          this.profileExists.set(true);
          this.bodyForm = this.responseToForm(profile);
        }
      });
  }

  protected startEditPersonal(): void {
    const u = this.currentUser();
    if (u) {
      this.personalForm = { firstName: u.firstName, lastName: u.lastName };
    }
    this.personalError.set(null);
    this.editingPersonal.set(true);
  }

  protected cancelEditPersonal(): void {
    this.editingPersonal.set(false);
    this.personalError.set(null);
  }

  protected savePersonal(): void {
    this.personalError.set(null);
    this.savingPersonal.set(true);
    this.userService.updateMe(this.personalForm)
      .pipe(
        finalize(() => this.savingPersonal.set(false)),
        catchError(err => {
          this.personalError.set(this.extractError(err));
          return EMPTY;
        })
      )
      .subscribe(updated => {
        this.auth.updateUser({
          firstName: updated.firstName,
          lastName: updated.lastName,
        });
        this.editingPersonal.set(false);
      });
  }

  protected startEditBody(): void {
    this.bodyError.set(null);
    this.editingBody.set(true);
  }

  protected cancelEditBody(): void {
    this.editingBody.set(false);
    this.bodyError.set(null);
    this.loadProfile();
  }

  protected saveBody(): void {
    this.bodyError.set(null);
    this.savingBody.set(true);
    const request = this.normalizeBodyForm(this.bodyForm);
    const call$ = this.profileExists()
      ? this.profileService.update(request)
      : this.profileService.create(request);

    call$
      .pipe(
        finalize(() => this.savingBody.set(false)),
        catchError(err => {
          this.bodyError.set(this.extractError(err));
          return EMPTY;
        })
      )
      .subscribe(saved => {
        this.profileExists.set(true);
        this.bodyForm = this.responseToForm(saved);
        this.editingBody.set(false);
      });
  }

  protected openDeleteModal(): void {
    this.deleteConfirmInput.set('');
    this.deleteError.set(null);
    this.deleteModalOpen.set(true);
  }

  protected closeDeleteModal(): void {
    if (this.deletingAccount()) return;
    this.deleteModalOpen.set(false);
  }

  protected onDeleteInput(value: string): void {
    this.deleteConfirmInput.set(value);
  }

  protected confirmDelete(): void {
    if (!this.deleteConfirmed() || this.deletingAccount()) return;
    this.deleteError.set(null);
    this.deletingAccount.set(true);
    this.userService.deleteMe()
      .pipe(
        finalize(() => this.deletingAccount.set(false)),
        catchError(err => {
          this.deleteError.set(this.extractError(err));
          return EMPTY;
        })
      )
      .subscribe(() => {
        this.auth.logout();
        this.router.navigate(['/login'], { replaceUrl: true });
      });
  }

  private emptyBodyForm(): RunnerProfileRequest {
    return {
      gender: null,
      dateOfBirth: null,
      heightCm: null,
      weightKg: null,
      experienceLevel: null,
      goals: null,
    };
  }

  private responseToForm(p: RunnerProfileResponse): RunnerProfileRequest {
    return {
      gender: p.gender,
      dateOfBirth: p.dateOfBirth,
      heightCm: p.heightCm,
      weightKg: p.weightKg,
      experienceLevel: p.experienceLevel,
      goals: p.goals,
    };
  }

  private normalizeBodyForm(f: RunnerProfileRequest): RunnerProfileRequest {
    const blank = (v: unknown) => v === '' || v === undefined ? null : v;
    return {
      gender: (blank(f.gender) as Gender | null),
      dateOfBirth: (blank(f.dateOfBirth) as string | null),
      heightCm: f.heightCm === null || f.heightCm === undefined ? null : Number(f.heightCm),
      weightKg: f.weightKg === null || f.weightKg === undefined ? null : Number(f.weightKg),
      experienceLevel: (blank(f.experienceLevel) as ExperienceLevel | null),
      goals: (blank(f.goals) as string | null),
    };
  }

  private extractError(err: any): string {
    if (err?.error?.fields) {
      const fields = err.error.fields as Record<string, string>;
      const first = Object.values(fields)[0];
      if (first) return first;
    }
    return err?.error?.message ?? 'Something went wrong. Please try again.';
  }
}