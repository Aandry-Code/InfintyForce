export interface RutinaInfo {
  id: number;
  nombre: string;
  tipo: string;
  frecuencia: string;
}

export interface EjercicioPlanItem {
  detalleId: number;
  ejercicioId: number;
  nombre: string;
  grupoMuscular: string;
  series: number;
  repeticiones: string;
}

export interface MiPlanResponse {
  success: boolean;
  rutina: RutinaInfo | null;
  ejercicios: EjercicioPlanItem[];
}

export interface SolicitudSocioItem {
  id: number;
  objetivo: string;
  diasSemana: number;
  observaciones: string | null;
  observacionesEntrenador: string | null;
  estado: 'Pendiente' | 'Aprobada' | 'Rechazada' | string;
  rutinaNombre: string | null;
  fecha: string;
}

export interface SolicitudesSocioResponse {
  success: boolean;
  solicitudes: SolicitudSocioItem[];
}

export interface SolicitarRutinaRequest {
  objetivo: string;
  objetivoPersonalizado?: string;
  diasSemana: number;
  observaciones?: string;
}

export interface SolicitarRutinaResponse {
  success: boolean;
  message: string;
  solicitud: SolicitudSocioItem;
}

export interface EntrenadorMetricas {
  totalPendientes: number;
  totalAprobadasMes: number;
  totalSociosActivos: number;
}

export interface SolicitudPendienteItem {
  id: number;
  socioId: number;
  socioNombre: string;
  socioEmail: string;
  peso: number | null;
  altura: number | null;
  edad: number | null;
  genero: string | null;
  lesiones: string | null;
  diasSemana: number;
  objetivo: string;
  fechaSolicitud: string;
}

export interface EntrenadorDashboardResponse {
  success: boolean;
  metricas: EntrenadorMetricas;
  pendientes: SolicitudPendienteItem[];
  rutinas: RutinaInfo[];
}

export interface AsignarRutinaRequest {
  solicitudId: number;
  rutinaId: number;
  observacionesEntrenador?: string;
}

export interface RechazarSolicitudRequest {
  solicitudId: number;
  motivo: string;
}

export interface HistorialProcesadaItem {
  id: number;
  socioNombre: string;
  objetivo: string;
  rutinaNombre: string | null;
  observacionesEntrenador: string | null;
  estado: 'Aprobada' | 'Rechazada' | string;
  fecha: string;
}

export interface EntrenadorHistorialResponse {
  success: boolean;
  historial: HistorialProcesadaItem[];
}

export interface AccionEntrenadorResponse {
  success: boolean;
  message: string;
}

export interface RutinaEjercicioDetalleItem {
  ejercicioId: number;
  nombre: string;
  grupoMuscular: string;
  series: number;
  repeticiones: string;
}

export interface RutinaConDetalleItem {
  id: number;
  nombre: string;
  tipo: string;
  frecuencia: string;
  ejercicios: RutinaEjercicioDetalleItem[];
}

export interface RutinasCatalogoResponse {
  success: boolean;
  rutinas: RutinaConDetalleItem[];
}

export interface CrearRutinaEjercicioRequest {
  ejercicioId: number;
  series: number;
  repeticiones: string;
}

export interface CrearRutinaRequest {
  nombre: string;
  tipo: string;
  frecuencia: string;
  ejercicios: CrearRutinaEjercicioRequest[];
}

export interface CrearRutinaResponse {
  success: boolean;
  message: string;
  rutina: RutinaConDetalleItem;
}

export interface EjercicioItem {
  id: number;
  nombre: string;
  grupoMuscular: string;
}

export interface EjerciciosListResponse {
  success: boolean;
  ejercicios: EjercicioItem[];
}

export interface CrearEjercicioRequest {
  nombre: string;
  grupoMuscular: string;
}

export interface CrearEjercicioResponse {
  success: boolean;
  message: string;
  ejercicio: EjercicioItem;
}
