import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, output, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiErrorResponse } from '../../core/models/auth.model';
import { AuthService } from '../../core/services/auth.service';

const STRICT_EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function notBlankValidator(control: AbstractControl): ValidationErrors | null {
  const val = typeof control.value === 'string' ? control.value : '';
  return val.trim().length > 0 ? null : { blank: true };
}

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);

  readonly modalMode = input<boolean>(false);
  readonly closed = output<void>();

  readonly isSubmitting = this.authService.isLoading;
  readonly errorMessage = signal<string | null>(null);
  readonly isRateLimited = signal<boolean>(false);

  closeModal(): void {
    this.errorMessage.set(null);
    this.isRateLimited.set(false);
    this.closed.emit();
  }

  readonly loginForm = this.fb.nonNullable.group({
    email: [
      '',
      [
        Validators.required,
        notBlankValidator,
        Validators.pattern(STRICT_EMAIL_REGEX),
      ],
    ],
    password: ['', [Validators.required, notBlankValidator]],
  });

  onSubmit(): void {
    this.errorMessage.set(null);
    this.isRateLimited.set(false);

    const rawEmail = this.loginForm.controls.email.value.trim();
    const rawPassword = this.loginForm.controls.password.value;

    if (!rawEmail || !rawPassword.trim()) {
      this.loginForm.markAllAsTouched();
      this.errorMessage.set(
        'Debe ingresar su correo y contraseña sin espacios vacíos.'
      );
      return;
    }

    if (!STRICT_EMAIL_REGEX.test(rawEmail)) {
      this.loginForm.controls.email.markAsTouched();
      this.errorMessage.set('El formato del correo electrónico no es válido.');
      return;
    }

    this.authService.login(rawEmail, rawPassword).subscribe({
      error: (err: HttpErrorResponse) => {
        const apiError = err.error as Partial<ApiErrorResponse> | undefined;

        if (err.status === 429) {
          this.isRateLimited.set(true);
          this.errorMessage.set(
            apiError?.message ||
              'Demasiados intentos de inicio de sesión. Por favor espera 15 minutos.'
          );
          return;
        }

        if (err.status === 400) {
          this.errorMessage.set(
            apiError?.message ||
              'Los datos ingresados no cumplen con el formato requerido.'
          );
          return;
        }

        if (err.status === 401) {
          this.errorMessage.set(
            apiError?.message ||
              'Credenciales inválidas. Verifique los datos ingresados.'
          );
          return;
        }

        if (err.status === 0) {
          this.errorMessage.set(
            'No se pudo conectar con el servidor (http://localhost:8080). Verifica que el backend esté activo.'
          );
          return;
        }

        this.errorMessage.set(
          apiError?.message || 'Ocurrió un error al validar su sesión. Intente nuevamente.'
        );
      },
    });
  }
}
