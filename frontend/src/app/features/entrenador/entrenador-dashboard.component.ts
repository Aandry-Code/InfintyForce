import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  EjercicioItem,
  EntrenadorMetricas,
  HistorialProcesadaItem,
  RutinaConDetalleItem,
  SolicitudPendienteItem,
} from '../../core/models/rutinas-entrenador.model';
import { AuthService } from '../../core/services/auth.service';
import { EntrenadorService } from '../../core/services/entrenador.service';

type EntrenadorTab = 'pendientes' | 'plantillas' | 'historial';

interface DraftEjercicioRow {
  ejercicioId: number;
  nombre: string;
  grupoMuscular: string;
  series: number;
  repeticiones: string;
}

@Component({
  selector: 'app-entrenador-dashboard',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './entrenador-dashboard.component.html',
})
export class EntrenadorDashboardComponent implements OnInit {
  private readonly entrenadorService = inject(EntrenadorService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly currentUser = this.authService.currentUser;
  readonly activeTab = signal<EntrenadorTab>('pendientes');
  readonly apiConnected = signal<boolean | null>(null);
  readonly loading = signal<boolean>(true);
  readonly processingAction = signal<boolean>(false);

  readonly metricas = signal<EntrenadorMetricas>({
    totalPendientes: 0,
    totalAprobadasMes: 0,
    totalSociosActivos: 0,
  });
  readonly pendientes = signal<SolicitudPendienteItem[]>([]);
  readonly rutinasConDetalle = signal<RutinaConDetalleItem[]>([]);
  readonly ejerciciosCatalogo = signal<EjercicioItem[]>([]);
  readonly historial = signal<HistorialProcesadaItem[]>([]);

  readonly feedbackMessage = signal<string | null>(null);
  readonly feedbackType = signal<'success' | 'error'>('success');

  readonly selectedForAssign = signal<SolicitudPendienteItem | null>(null);
  readonly selectedForReject = signal<SolicitudPendienteItem | null>(null);
  readonly selectedRutinaIdForPreview = signal<number>(0);

  readonly selectedRutinaPreview = computed(() => {
    const id = Number(this.selectedRutinaIdForPreview());
    return this.rutinasConDetalle().find((r) => r.id === id) ?? null;
  });

  readonly builderModalOpen = signal<boolean>(false);
  readonly quickExerciseOpen = signal<boolean>(false);
  readonly draftEjercicios = signal<DraftEjercicioRow[]>([]);

  readonly tiposRutina = [
    'Hipertrofia',
    'Fuerza',
    'Definición',
    'Mantenimiento',
    'Rehabilitación',
  ];

  readonly gruposMusculares = [
    'Pectoral',
    'Dorsal',
    'Cuádriceps',
    'Isquiosurales',
    'Deltoides',
    'Brazos',
    'Core',
    'Cardio',
  ];

  readonly assignForm = this.fb.nonNullable.group({
    rutinaId: [1, [Validators.required]],
    observacionesEntrenador: [''],
  });

  readonly rejectForm = this.fb.nonNullable.group({
    motivo: ['', [Validators.required]],
  });

  readonly builderForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(3)]],
    tipo: ['Hipertrofia', [Validators.required]],
    frecuencia: ['4 días por semana', [Validators.required]],
  });

  readonly addRowForm = this.fb.nonNullable.group({
    ejercicioId: [0, [Validators.required]],
    series: [4, [Validators.required, Validators.min(1)]],
    repeticiones: ['10 - 12 reps', [Validators.required]],
  });

  readonly quickExerciseForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(2)]],
    grupoMuscular: ['Pectoral', [Validators.required]],
  });

  ngOnInit(): void {
    this.cargarTodo();
  }

  cargarTodo(): void {
    this.loading.set(true);
    forkJoin({
      dashboard: this.entrenadorService.getDashboard(),
      historial: this.entrenadorService.getHistorial(),
      rutinas: this.entrenadorService.getRutinasConDetalle(),
      ejercicios: this.entrenadorService.getEjercicios(),
    }).subscribe({
      next: ({ dashboard, historial, rutinas, ejercicios }) => {
        this.apiConnected.set(true);
        this.metricas.set(dashboard.metricas);
        this.pendientes.set(dashboard.pendientes ?? []);
        this.historial.set(historial.historial ?? []);
        this.rutinasConDetalle.set(rutinas.rutinas ?? []);
        this.ejerciciosCatalogo.set(ejercicios.ejercicios ?? []);

        const firstEjId = ejercicios.ejercicios?.[0]?.id ?? 0;
        if (firstEjId > 0 && this.addRowForm.controls.ejercicioId.value === 0) {
          this.addRowForm.patchValue({ ejercicioId: firstEjId });
        }
        this.loading.set(false);
      },
      error: () => {
        this.apiConnected.set(false);
        this.loading.set(false);
      },
    });
  }

  abrirModalAsignar(sol: SolicitudPendienteItem): void {
    this.selectedForReject.set(null);
    this.selectedForAssign.set(sol);
    const defaultRutinaId = this.rutinasConDetalle()[0]?.id ?? 1;
    this.selectedRutinaIdForPreview.set(defaultRutinaId);
    this.assignForm.setValue({
      rutinaId: defaultRutinaId,
      observacionesEntrenador: '',
    });
  }

  onRutinaSelectChange(value: string): void {
    const id = Number(value);
    this.selectedRutinaIdForPreview.set(id);
    this.assignForm.patchValue({ rutinaId: id });
  }

  abrirModalRechazar(sol: SolicitudPendienteItem): void {
    this.selectedForAssign.set(null);
    this.selectedForReject.set(sol);
    this.rejectForm.setValue({ motivo: '' });
  }

  cerrarModales(): void {
    this.selectedForAssign.set(null);
    this.selectedForReject.set(null);
  }

  confirmarAsignacion(): void {
    const sol = this.selectedForAssign();
    if (!sol) return;

    const raw = this.assignForm.getRawValue();
    this.processingAction.set(true);

    this.entrenadorService
      .asignarRutina({
        solicitudId: sol.id,
        rutinaId: Number(raw.rutinaId),
        observacionesEntrenador: raw.observacionesEntrenador,
      })
      .subscribe({
        next: (res) => {
          this.processingAction.set(false);
          this.cerrarModales();
          this.showSuccess(res.message);
          this.cargarTodo();
        },
        error: (err) => {
          this.processingAction.set(false);
          this.showError(err?.error?.message || 'Error al asignar la rutina.');
        },
      });
  }

  confirmarRechazo(): void {
    const sol = this.selectedForReject();
    if (!sol) return;

    const motivo = this.rejectForm.controls.motivo.value.trim();
    if (!motivo) {
      this.showError('El motivo del rechazo es obligatorio.');
      return;
    }

    this.processingAction.set(true);
    this.entrenadorService
      .rechazarSolicitud({
        solicitudId: sol.id,
        motivo,
      })
      .subscribe({
        next: (res) => {
          this.processingAction.set(false);
          this.cerrarModales();
          this.showSuccess(res.message);
          this.cargarTodo();
        },
        error: (err) => {
          this.processingAction.set(false);
          this.showError(err?.error?.message || 'Error al rechazar la solicitud.');
        },
      });
  }

  abrirBuilderPlantilla(): void {
    this.builderForm.reset({
      nombre: '',
      tipo: 'Hipertrofia',
      frecuencia: '4 días por semana',
    });
    this.draftEjercicios.set([]);
    this.quickExerciseOpen.set(false);
    const firstEjId = this.ejerciciosCatalogo()[0]?.id ?? 0;
    this.addRowForm.reset({
      ejercicioId: firstEjId,
      series: 4,
      repeticiones: '10 - 12 reps',
    });
    this.builderModalOpen.set(true);
  }

  agregarEjercicioBorrador(): void {
    const raw = this.addRowForm.getRawValue();
    const ejId = Number(raw.ejercicioId);
    const ejercicio = this.ejerciciosCatalogo().find((e) => e.id === ejId);
    if (!ejercicio) {
      this.showError('Selecciona un ejercicio válido.');
      return;
    }
    if (raw.series < 1 || !raw.repeticiones.trim()) {
      this.showError('Indica series (>= 1) y repeticiones.');
      return;
    }

    this.draftEjercicios.update((rows) => [
      ...rows,
      {
        ejercicioId: ejercicio.id,
        nombre: ejercicio.nombre,
        grupoMuscular: ejercicio.grupoMuscular,
        series: Number(raw.series),
        repeticiones: raw.repeticiones.trim(),
      },
    ]);
  }

  quitarEjercicioBorrador(index: number): void {
    this.draftEjercicios.update((rows) => rows.filter((_, i) => i !== index));
  }

  guardarEjercicioRapido(): void {
    if (this.quickExerciseForm.invalid) {
      this.showError('Completa el nombre y grupo muscular del nuevo ejercicio.');
      return;
    }
    const raw = this.quickExerciseForm.getRawValue();
    this.processingAction.set(true);
    this.entrenadorService
      .crearEjercicio({
        nombre: raw.nombre.trim(),
        grupoMuscular: raw.grupoMuscular,
      })
      .subscribe({
        next: (res) => {
          this.processingAction.set(false);
          this.ejerciciosCatalogo.update((list) => [...list, res.ejercicio]);
          this.addRowForm.patchValue({ ejercicioId: res.ejercicio.id });
          this.quickExerciseForm.reset({ nombre: '', grupoMuscular: 'Pectoral' });
          this.quickExerciseOpen.set(false);
          this.showSuccess(res.message);
        },
        error: (err) => {
          this.processingAction.set(false);
          this.showError(err?.error?.message || 'No se pudo crear el ejercicio.');
        },
      });
  }

  guardarNuevaPlantilla(): void {
    if (this.builderForm.invalid) {
      this.showError('Completa el nombre, enfoque y frecuencia de la plantilla.');
      return;
    }
    if (this.draftEjercicios().length === 0) {
      this.showError('Debes añadir al menos un ejercicio a la plantilla.');
      return;
    }

    const raw = this.builderForm.getRawValue();
    this.processingAction.set(true);
    this.entrenadorService
      .crearRutina({
        nombre: raw.nombre.trim(),
        tipo: raw.tipo,
        frecuencia: raw.frecuencia.trim(),
        ejercicios: this.draftEjercicios().map((e) => ({
          ejercicioId: e.ejercicioId,
          series: e.series,
          repeticiones: e.repeticiones,
        })),
      })
      .subscribe({
        next: (res) => {
          this.processingAction.set(false);
          this.builderModalOpen.set(false);
          this.showSuccess(res.message);
          this.cargarTodo();
        },
        error: (err) => {
          this.processingAction.set(false);
          this.showError(err?.error?.message || 'No se pudo crear la plantilla.');
        },
      });
  }

  logout(): void {
    this.authService.logout();
  }

  private showSuccess(msg: string): void {
    this.feedbackType.set('success');
    this.feedbackMessage.set(msg);
  }

  private showError(msg: string): void {
    this.feedbackType.set('error');
    this.feedbackMessage.set(msg);
  }
}
