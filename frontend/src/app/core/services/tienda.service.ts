import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CheckoutRequest,
  CheckoutResponse,
  MisPedidosResponse,
  ProductosListResponse,
} from '../models/tienda-admin.model';

@Injectable({ providedIn: 'root' })
export class TiendaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  getProductos(): Observable<ProductosListResponse> {
    return this.http.get<ProductosListResponse>(`${this.apiUrl}/productos`);
  }

  checkout(payload: CheckoutRequest): Observable<CheckoutResponse> {
    return this.http.post<CheckoutResponse>(`${this.apiUrl}/tienda/checkout`, payload);
  }

  getMisPedidos(): Observable<MisPedidosResponse> {
    return this.http.get<MisPedidosResponse>(`${this.apiUrl}/tienda/mis-pedidos`);
  }
}
