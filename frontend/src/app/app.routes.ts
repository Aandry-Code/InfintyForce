import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';
import { roleGuard } from './core/guards/role.guard';
import { UserRole } from './core/models/auth.model';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () =>
      import('./features/landing/landing.component').then((m) => m.LandingComponent),
  },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['socio', 'entrenador'] satisfies UserRole[] },
    loadComponent: () =>
      import('./features/socio/socio-layout.component').then((m) => m.SocioLayoutComponent),
    children: [
      {
        path: 'socio-dashboard',
        loadComponent: () =>
          import('./features/socio/socio-dashboard.component').then(
            (m) => m.SocioDashboardComponent
          ),
      },
      {
        path: 'rutinas',
        loadComponent: () =>
          import('./features/socio/rutinas.component').then((m) => m.RutinasComponent),
      },
      {
        path: 'nutricion',
        loadComponent: () =>
          import('./features/socio/nutricion.component').then((m) => m.NutricionComponent),
      },
      {
        path: 'tienda',
        loadComponent: () =>
          import('./features/socio/tienda.component').then((m) => m.TiendaComponent),
      },
    ],
  },
  {
    path: 'entrenador-dashboard',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['entrenador'] satisfies UserRole[] },
    loadComponent: () =>
      import('./features/entrenador/entrenador-dashboard.component').then(
        (m) => m.EntrenadorDashboardComponent
      ),
  },
  {
    path: 'admin-dashboard',
    canActivate: [authGuard, roleGuard],
    data: { roles: ['admin'] satisfies UserRole[] },
    loadComponent: () =>
      import('./features/admin/admin-dashboard.component').then(
        (m) => m.AdminDashboardComponent
      ),
  },
  {
    path: '**',
    redirectTo: '',
  },
];
