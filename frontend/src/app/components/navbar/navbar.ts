import { Component, HostListener, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';
import { Auth } from '../../services/auth.service';
import { StreakService } from '../../services/streak.service';
import { catchError, of } from 'rxjs';

@Component({
  selector: 'app-navbar',
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss',
})
export class Navbar implements OnInit {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly streakService = inject(StreakService);

  protected readonly dropdownOpen = signal(false);
  protected readonly streakCount = signal<number>(0);
  protected readonly currentUser = this.auth.currentUser;

  protected readonly userInitials = computed(() => {
    const user = this.currentUser();
    if (!user) return '?';
    const first = user.firstName?.[0] ?? '';
    const last = user.lastName?.[0] ?? '';
    return (first + last).toUpperCase() || '?';
  });

  ngOnInit(): void {
    this.loadStreak();
  }
 
  private loadStreak(): void {
    this.streakService.getStreak()
      .pipe(catchError(() => of(null)))
      .subscribe(s => {
        if (s) this.streakCount.set(s.currentStreak);
      });
  }

  toggleDropdown(event: MouseEvent): void {
    event.stopPropagation();
    this.dropdownOpen.update(v => !v);
  }

  @HostListener('document:click')
  onDocumentClick(): void {
    if (this.dropdownOpen()) {
      this.dropdownOpen.set(false);
    }
  }

  goToProfile(): void {
    this.dropdownOpen.set(false);
    this.router.navigate(['/profile']);
  }

  logout(): void {
    this.dropdownOpen.set(false);
    this.auth.logout();
    this.router.navigate(['/login'], { replaceUrl: true });
  }
}
