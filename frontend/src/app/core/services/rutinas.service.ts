import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  MiPlanResponse,
  SolicitarRutinaRequest,
  SolicitarRutinaResponse,
  SolicitudesSocioResponse,
} from '../models/rutinas-entrenador.model';

@Injectable({ providedIn: 'root' })
export class RutinasService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/rutinas`;

  getMiPlan(): Observable<MiPlanResponse> {
    return this.http.get<MiPlanResponse>(`${this.apiUrl}/mi-plan`);
  }

  getMisSolicitudes(): Observable<SolicitudesSocioResponse> {
    return this.http.get<SolicitudesSocioResponse>(`${this.apiUrl}/solicitudes`);
  }

  solicitarRutina(payload: SolicitarRutinaRequest): Observable<SolicitarRutinaResponse> {
    return this.http.post<SolicitarRutinaResponse>(`${this.apiUrl}/solicitar`, payload);
  }
}
