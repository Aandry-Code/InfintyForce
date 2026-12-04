import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ActualizarStockRequest,
  AdminActionResponse,
  AdminDashboardResponse,
  CrearProductoResponse,
  PedidoDetalleResponse,
  RegistrarSocioRequest,
  RenovarMembresiaRequest,
} from '../models/tienda-admin.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  getDashboard(): Observable<AdminDashboardResponse> {
    return this.http.get<AdminDashboardResponse>(`${this.apiUrl}/admin/dashboard`);
  }

  registrarSocio(payload: RegistrarSocioRequest): Observable<AdminActionResponse> {
    return this.http.post<AdminActionResponse>(`${this.apiUrl}/admin/registrar-socio`, payload);
  }

  renovarMembresia(payload: RenovarMembresiaRequest): Observable<AdminActionResponse> {
    return this.http.post<AdminActionResponse>(`${this.apiUrl}/admin/renovar-membresia`, payload);
  }

  crearProducto(formData: FormData): Observable<CrearProductoResponse> {
    return this.http.post<CrearProductoResponse>(`${this.apiUrl}/productos`, formData);
  }

  actualizarStock(payload: ActualizarStockRequest): Observable<AdminActionResponse> {
    return this.http.post<AdminActionResponse>(`${this.apiUrl}/admin/actualizar-stock`, payload);
  }

  cobrarPedido(pedidoId: number): Observable<AdminActionResponse> {
    return this.http.post<AdminActionResponse>(`${this.apiUrl}/admin/pedidos/cobrar`, { pedidoId });
  }

  cancelarPedido(pedidoId: number): Observable<AdminActionResponse> {
    return this.http.post<AdminActionResponse>(`${this.apiUrl}/admin/pedidos/cancelar`, { pedidoId });
  }

  getPedidoDetalle(pedidoId: number): Observable<PedidoDetalleResponse> {
    return this.http.get<PedidoDetalleResponse>(`${this.apiUrl}/admin/pedidos/${pedidoId}/detalle`);
  }
}
