export interface SocioDashboardData {
  success: boolean;
  membresia: {
    tipo: string;
    estado: string;
    fechaVencimiento: string;
    activa: boolean;
  };
  asistencias: {
    totalMes: number;
    ultimaAsistencia: string;
  };
  rutina: {
    id: number;
    nombre: string;
    tipo: string;
    frecuencia: string;
  };
}

export interface AsistenciaRegistroResponse {
  success: boolean;
  message: string;
  totalAsistencias: number;
  ultimaAsistencia: string;
}

export interface EstadoHoyResponse {
  asistioHoy: boolean;
  hora: string | null;
}

export interface DiaAsistenciaDetalle {
  dia: number;
  hora: string;
}

export interface CalendarioMesResponse {
  success: boolean;
  diasAsistidos: number[];
  detalles: DiaAsistenciaDetalle[];
  mes: string;
  anio: number;
  total: number;
}

export interface ReinicioAsistenciaResponse {
  success: boolean;
  message: string;
  totalAsistencias: number;
}

export interface BiometriaData {
  success: boolean;
  peso: number | null;
  altura: number | null;
  edad: number | null;
  genero: string | null;
  message?: string;
}

export interface ActualizarBiometriaPayload {
  peso: number;
  altura: number;
  edad: number;
  genero: 'Masculino' | 'Femenino';
}
