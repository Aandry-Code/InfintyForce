import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { LoginComponent } from '../auth/login.component';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [LoginComponent],
  templateUrl: './landing.component.html',
  styleUrl: './landing.component.css',
})
export class LandingComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly isAuthenticated = this.authService.isAuthenticated;
  readonly loginModalOpen = signal<boolean>(false);

  readonly dashboardRoute = computed(() =>
    this.isAuthenticated() ? this.authService.getDashboardRoute() : '/login'
  );

  openAccess(): void {
    if (this.isAuthenticated()) {
      this.router.navigateByUrl(this.dashboardRoute());
      return;
    }
    this.loginModalOpen.set(true);
  }
}
