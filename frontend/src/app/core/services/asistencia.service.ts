import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AsistenciaRegistroResponse,
  CalendarioMesResponse,
  EstadoHoyResponse,
  ReinicioAsistenciaResponse,
} from '../models/socio.model';

@Injectable({
  providedIn: 'root',
})
export class AsistenciaService {
  private readonly http = inject(HttpClient);

  registrarAsistencia(): Observable<AsistenciaRegistroResponse> {
    return this.http.post<AsistenciaRegistroResponse>(`${environment.apiUrl}/asistencia`, {});
  }

  getEstadoHoy(): Observable<EstadoHoyResponse> {
    return this.http.get<EstadoHoyResponse>(`${environment.apiUrl}/asistencia/estado-hoy`);
  }

  getCalendarioMes(): Observable<CalendarioMesResponse> {
    return this.http.get<CalendarioMesResponse>(`${environment.apiUrl}/asistencia/calendario-mes`);
  }

  reiniciarHoy(): Observable<ReinicioAsistenciaResponse> {
    return this.http.post<ReinicioAsistenciaResponse>(
      `${environment.apiUrl}/asistencia/reiniciar-hoy`,
      {}
    );
  }
}
