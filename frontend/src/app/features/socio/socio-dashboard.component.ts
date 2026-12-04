import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  ApiErrorResponse,
} from '../../core/models/auth.model';
import {
  CalendarioMesResponse,
  SocioDashboardData,
} from '../../core/models/socio.model';
import { AsistenciaService } from '../../core/services/asistencia.service';
import { AuthService } from '../../core/services/auth.service';
import { SocioService } from '../../core/services/socio.service';

type EstadoEntrenamiento = 'inactivo' | 'activo' | 'completado';

export interface CalendarioCelda {
  vacia: boolean;
  dia?: number;
  asistio?: boolean;
  esHoy?: boolean;
  hora?: string | null;
}

const STORAGE_INICIO_KEY = 'inicio_entrenamiento';

@Component({
  selector: 'app-socio-dashboard',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './socio-dashboard.component.html',
})
export class SocioDashboardComponent implements OnInit, OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly socioService = inject(SocioService);
  private readonly asistenciaService = inject(AsistenciaService);

  readonly currentUser = this.authService.currentUser;

  readonly dashboardData = signal<SocioDashboardData | null>(null);
  readonly calendarioData = signal<CalendarioMesResponse | null>(null);
  readonly cargandoInicial = signal(true);

  readonly estadoEntrenamiento = signal<EstadoEntrenamiento>('inactivo');
  readonly procesandoAsistencia = signal(false);
  readonly tiempoFormateado = signal('00:00:00');

  readonly alertaMensaje = signal<string | null>(null);
  readonly alertaEsExito = signal(true);

  private inicioTimestamp: number | null = null;
  private intervaloCronometro: ReturnType<typeof setInterval> | null = null;

  readonly celdasCalendario = computed<CalendarioCelda[]>(() => {
    const cal = this.calendarioData();
    const ahora = new Date();
    const anio = cal?.anio ?? ahora.getFullYear();
    const mesIndex = cal ? this.obtenerMesIndex(cal.mes, ahora.getMonth()) : ahora.getMonth();

    const primerDiaSemana = new Date(anio, mesIndex, 1).getDay();
    const offsetLunes = primerDiaSemana === 0 ? 6 : primerDiaSemana - 1;
    const totalDiasMes = new Date(anio, mesIndex + 1, 0).getDate();

    const mapaHoras = new Map<number, string>();
    for (const det of cal?.detalles ?? []) {
      mapaHoras.set(det.dia, det.hora);
    }
    const diasSet = new Set<number>(cal?.diasAsistidos ?? []);

    const celdas: CalendarioCelda[] = [];
    for (let i = 0; i < offsetLunes; i++) {
      celdas.push({ vacia: true });
    }

    const esMesActual = anio === ahora.getFullYear() && mesIndex === ahora.getMonth();
    const diaHoy = ahora.getDate();

    for (let dia = 1; dia <= totalDiasMes; dia++) {
      celdas.push({
        vacia: false,
        dia,
        asistio: diasSet.has(dia),
        esHoy: esMesActual && dia === diaHoy,
        hora: mapaHoras.get(dia) ?? null,
      });
    }

    return celdas;
  });

  ngOnInit(): void {
    forkJoin({
      dashboard: this.socioService.getDashboardData(),
      calendario: this.asistenciaService.getCalendarioMes(),
      estadoHoy: this.asistenciaService.getEstadoHoy(),
    }).subscribe({
      next: ({ dashboard, calendario, estadoHoy }) => {
        this.dashboardData.set(dashboard);
        this.calendarioData.set(calendario);
        this.cargandoInicial.set(false);
        this.sincronizarEstadoCronometro(estadoHoy.asistioHoy);
      },
      error: () => {
        this.cargandoInicial.set(false);
        this.mostrarAlerta('No se pudo cargar la información del dashboard.', false);
      },
    });
  }

  ngOnDestroy(): void {
    this.detenerIntervalo();
  }

  gestionarEntrenamiento(): void {
    if (this.estadoEntrenamiento() === 'activo') {
      this.finalizarRutina();
      return;
    }

    if (this.estadoEntrenamiento() === 'completado' || this.procesandoAsistencia()) {
      return;
    }

    this.procesandoAsistencia.set(true);

    this.asistenciaService.registrarAsistencia().subscribe({
      next: (res) => {
        this.procesandoAsistencia.set(false);
        const now = Date.now();
        localStorage.setItem(STORAGE_INICIO_KEY, String(now));
        this.iniciarCronometro(now);

        this.dashboardData.update((prev) =>
          prev
            ? {
                ...prev,
                asistencias: {
                  totalMes: res.totalAsistencias,
                  ultimaAsistencia: res.ultimaAsistencia,
                },
              }
            : prev
        );

        this.recargarCalendario();
        this.mostrarAlerta(res.message || 'Asistencia registrada correctamente.', true);
      },
      error: (err: HttpErrorResponse) => {
        this.procesandoAsistencia.set(false);
        const apiError = err.error as Partial<ApiErrorResponse> | undefined;
        const msg = apiError?.message || 'No fue posible registrar la asistencia.';

        if (err.status === 400 && msg.includes('Ya has registrado')) {
          const now = Date.now();
          localStorage.setItem(STORAGE_INICIO_KEY, String(now));
          this.iniciarCronometro(now);
          this.recargarCalendario();
          return;
        }

        this.mostrarAlerta(msg, false);
      },
    });
  }

  finalizarRutina(): void {
    this.detenerIntervalo();

    const diff = this.inicioTimestamp
      ? Math.floor((Date.now() - this.inicioTimestamp) / 1000)
      : 0;
    const minutos = Math.max(1, Math.round(diff / 60));

    localStorage.removeItem(STORAGE_INICIO_KEY);
    localStorage.setItem(this.getHoyKey(), 'true');

    this.estadoEntrenamiento.set('completado');
    this.mostrarAlerta(`¡Excelente entrenamiento! Has completado ${minutos} minutos de sesión`, true);
  }

  reiniciarEntrenamiento(): void {
    this.detenerIntervalo();
    this.inicioTimestamp = null;
    this.estadoEntrenamiento.set('inactivo');
    this.tiempoFormateado.set('00:00:00');

    localStorage.removeItem(this.getHoyKey());
    localStorage.removeItem(STORAGE_INICIO_KEY);

    this.asistenciaService.reiniciarHoy().subscribe({
      next: (res) => {
        this.dashboardData.update((prev) =>
          prev
            ? {
                ...prev,
                asistencias: {
                  ...prev.asistencias,
                  totalMes: res.totalAsistencias,
                },
              }
            : prev
        );
        this.recargarCalendario();
        this.mostrarAlerta('Se ha habilitado la rutina para que puedas marcar tu asistencia nuevamente.', true);
      },
      error: () => {
        this.mostrarAlerta('No se pudo reiniciar la asistencia en el servidor.', false);
      },
    });
  }

  cerrarAlerta(): void {
    this.alertaMensaje.set(null);
  }

  private sincronizarEstadoCronometro(asistioHoy: boolean): void {
    const hoyKey = this.getHoyKey();
    const inicioGuardado = localStorage.getItem(STORAGE_INICIO_KEY);

    if (!asistioHoy) {
      localStorage.removeItem(hoyKey);
      localStorage.removeItem(STORAGE_INICIO_KEY);
      this.estadoEntrenamiento.set('inactivo');
      this.tiempoFormateado.set('00:00:00');
      return;
    }

    if (inicioGuardado) {
      const parsed = parseInt(inicioGuardado, 10);
      if (!Number.isNaN(parsed)) {
        this.iniciarCronometro(parsed);
        return;
      }
    }

    this.estadoEntrenamiento.set('completado');
  }

  private iniciarCronometro(timestamp: number): void {
    this.inicioTimestamp = timestamp;
    this.estadoEntrenamiento.set('activo');
    this.detenerIntervalo();

    const tick = () => {
      if (!this.inicioTimestamp) return;
      const diff = Math.max(0, Math.floor((Date.now() - this.inicioTimestamp) / 1000));
      this.tiempoFormateado.set(this.formatearTiempo(diff));
    };

    tick();
    this.intervaloCronometro = setInterval(tick, 1000);
  }

  private detenerIntervalo(): void {
    if (this.intervaloCronometro !== null) {
      clearInterval(this.intervaloCronometro);
      this.intervaloCronometro = null;
    }
  }

  private recargarCalendario(): void {
    this.asistenciaService.getCalendarioMes().subscribe({
      next: (cal) => this.calendarioData.set(cal),
    });
  }

  private mostrarAlerta(mensaje: string, esExito: boolean): void {
    this.alertaEsExito.set(esExito);
    this.alertaMensaje.set(mensaje);
  }

  private getHoyKey(): string {
    return 'rutina_completada_hoy_' + new Date().toISOString().split('T')[0];
  }

  private formatearTiempo(segundosTotales: number): string {
    const h = String(Math.floor(segundosTotales / 3600)).padStart(2, '0');
    const m = String(Math.floor((segundosTotales % 3600) / 60)).padStart(2, '0');
    const s = String(segundosTotales % 60).padStart(2, '0');
    return `${h}:${m}:${s}`;
  }

  private obtenerMesIndex(mesNombre: string, fallbackIndex: number): number {
    const meses = [
      'enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio',
      'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre',
    ];
    const idx = meses.indexOf(mesNombre.trim().toLowerCase());
    return idx >= 0 ? idx : fallbackIndex;
  }
}
