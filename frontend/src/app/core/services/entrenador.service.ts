import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AccionEntrenadorResponse,
  AsignarRutinaRequest,
  CrearEjercicioRequest,
  CrearEjercicioResponse,
  CrearRutinaRequest,
  CrearRutinaResponse,
  EjerciciosListResponse,
  EntrenadorDashboardResponse,
  EntrenadorHistorialResponse,
  RechazarSolicitudRequest,
  RutinasCatalogoResponse,
} from '../models/rutinas-entrenador.model';

@Injectable({ providedIn: 'root' })
export class EntrenadorService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/entrenador`;

  getDashboard(): Observable<EntrenadorDashboardResponse> {
    return this.http.get<EntrenadorDashboardResponse>(`${this.apiUrl}/dashboard`);
  }

  asignarRutina(payload: AsignarRutinaRequest): Observable<AccionEntrenadorResponse> {
    return this.http.post<AccionEntrenadorResponse>(`${this.apiUrl}/solicitudes/asignar`, payload);
  }

  rechazarSolicitud(payload: RechazarSolicitudRequest): Observable<AccionEntrenadorResponse> {
    return this.http.post<AccionEntrenadorResponse>(`${this.apiUrl}/solicitudes/rechazar`, payload);
  }

  getHistorial(): Observable<EntrenadorHistorialResponse> {
    return this.http.get<EntrenadorHistorialResponse>(`${this.apiUrl}/solicitudes/historial`);
  }

  getRutinasConDetalle(): Observable<RutinasCatalogoResponse> {
    return this.http.get<RutinasCatalogoResponse>(`${this.apiUrl}/rutinas`);
  }

  crearRutina(payload: CrearRutinaRequest): Observable<CrearRutinaResponse> {
    return this.http.post<CrearRutinaResponse>(`${this.apiUrl}/rutinas`, payload);
  }

  getEjercicios(): Observable<EjerciciosListResponse> {
    return this.http.get<EjerciciosListResponse>(`${this.apiUrl}/ejercicios`);
  }

  crearEjercicio(payload: CrearEjercicioRequest): Observable<CrearEjercicioResponse> {
    return this.http.post<CrearEjercicioResponse>(`${this.apiUrl}/ejercicios`, payload);
  }
}
