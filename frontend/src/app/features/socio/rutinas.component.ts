import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  EjercicioPlanItem,
  RutinaInfo,
  SolicitudSocioItem,
} from '../../core/models/rutinas-entrenador.model';
import { RutinasService } from '../../core/services/rutinas.service';

@Component({
  selector: 'app-rutinas',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './rutinas.component.html',
})
export class RutinasComponent implements OnInit {
  private readonly rutinasService = inject(RutinasService);
  private readonly fb = inject(FormBuilder);

  readonly activeTab = signal<'plan' | 'solicitar'>('plan');
  readonly loadingPlan = signal<boolean>(true);
  readonly loadingSolicitudes = signal<boolean>(true);
  readonly submitting = signal<boolean>(false);

  readonly rutina = signal<RutinaInfo | null>(null);
  readonly ejercicios = signal<EjercicioPlanItem[]>([]);
  readonly solicitudes = signal<SolicitudSocioItem[]>([]);

  readonly feedbackMessage = signal<string | null>(null);
  readonly feedbackType = signal<'success' | 'error'>('success');

  readonly objetivosOpciones = [
    'Hipertrofia Muscular',
    'Pérdida de Grasa y Definición',
    'Fuerza Máxima',
    'Acondicionamiento Físico',
    'Otro',
  ];

  readonly solicitudForm = this.fb.nonNullable.group({
    objetivo: ['Hipertrofia Muscular', [Validators.required]],
    objetivoPersonalizado: [''],
    diasSemana: [4, [Validators.required, Validators.min(1), Validators.max(7)]],
    observaciones: [''],
  });

  ngOnInit(): void {
    this.cargarPlan();
    this.cargarSolicitudes();
  }

  isOtroObjetivo(): boolean {
    return this.solicitudForm.controls.objetivo.value === 'Otro';
  }

  cargarPlan(): void {
    this.loadingPlan.set(true);
    this.rutinasService.getMiPlan().subscribe({
      next: (res) => {
        this.rutina.set(res.rutina);
        this.ejercicios.set(res.ejercicios ?? []);
        this.loadingPlan.set(false);
      },
      error: () => {
        this.loadingPlan.set(false);
      },
    });
  }

  cargarSolicitudes(): void {
    this.loadingSolicitudes.set(true);
    this.rutinasService.getMisSolicitudes().subscribe({
      next: (res) => {
        this.solicitudes.set(res.solicitudes ?? []);
        this.loadingSolicitudes.set(false);
      },
      error: () => {
        this.loadingSolicitudes.set(false);
      },
    });
  }

  enviarSolicitud(): void {
    this.feedbackMessage.set(null);

    const raw = this.solicitudForm.getRawValue();
    if (this.isOtroObjetivo()) {
      const custom = raw.objetivoPersonalizado.trim();
      if (custom.length < 3 || custom.length > 150) {
        this.feedbackType.set('error');
        this.feedbackMessage.set('El objetivo personalizado debe tener entre 3 y 150 caracteres.');
        return;
      }
    }

    if (raw.diasSemana < 1 || raw.diasSemana > 7) {
      this.feedbackType.set('error');
      this.feedbackMessage.set('Los días por semana deben estar entre 1 y 7.');
      return;
    }

    this.submitting.set(true);
    this.rutinasService
      .solicitarRutina({
        objetivo: raw.objetivo,
        objetivoPersonalizado: raw.objetivoPersonalizado,
        diasSemana: Number(raw.diasSemana),
        observaciones: raw.observaciones,
      })
      .subscribe({
        next: (res) => {
          this.submitting.set(false);
          this.feedbackType.set('success');
          this.feedbackMessage.set(res.message);
          this.solicitudForm.patchValue({
            objetivoPersonalizado: '',
            observaciones: '',
          });
          this.cargarSolicitudes();
        },
        error: (err) => {
          this.submitting.set(false);
          this.feedbackType.set('error');
          this.feedbackMessage.set(
            err?.error?.message || 'No se pudo enviar la solicitud de rutina.'
          );
        },
      });
  }
}
