import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SocioDashboardData } from '../models/socio.model';

@Injectable({
  providedIn: 'root',
})
export class SocioService {
  private readonly http = inject(HttpClient);

  getDashboardData(): Observable<SocioDashboardData> {
    return this.http.get<SocioDashboardData>(`${environment.apiUrl}/socio/dashboard-data`);
  }
}
