import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ActualizarBiometriaPayload, BiometriaData } from '../models/socio.model';

@Injectable({
  providedIn: 'root',
})
export class NutricionService {
  private readonly http = inject(HttpClient);

  getBiometria(): Observable<BiometriaData> {
    return this.http.get<BiometriaData>(`${environment.apiUrl}/nutricion/biometria`);
  }

  actualizarBiometria(payload: ActualizarBiometriaPayload): Observable<BiometriaData> {
    return this.http.post<BiometriaData>(
      `${environment.apiUrl}/nutricion/actualizar-biometria`,
      payload
    );
  }
}
