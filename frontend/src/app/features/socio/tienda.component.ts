import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import {
  CheckoutResponse,
  PedidoSocioItem,
  ProductoItem,
} from '../../core/models/tienda-admin.model';
import { CartService } from '../../core/services/cart.service';
import { TiendaService } from '../../core/services/tienda.service';

@Component({
  selector: 'app-tienda',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './tienda.component.html',
})
export class TiendaComponent implements OnInit {
  private readonly tiendaService = inject(TiendaService);
  readonly cartService = inject(CartService);

  private readonly backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');

  readonly productos = signal<ProductoItem[]>([]);
  readonly pedidos = signal<PedidoSocioItem[]>([]);
  readonly loadingProductos = signal<boolean>(true);
  readonly checkingOut = signal<boolean>(false);

  readonly cartModalOpen = signal<boolean>(false);
  readonly ticketGenerado = signal<CheckoutResponse | null>(null);
  readonly addedProductId = signal<number | null>(null);

  readonly metodoPago = signal<string>('Efectivo en Recepción');
  readonly metodosPago = ['Efectivo en Recepción', 'Yape / Plin', 'Tarjeta POS'];

  readonly feedbackMessage = signal<string | null>(null);
  readonly feedbackType = signal<'success' | 'error'>('success');

  ngOnInit(): void {
    this.cargarProductos();
    this.cargarPedidos();
  }

  cargarProductos(): void {
    this.loadingProductos.set(true);
    this.tiendaService.getProductos().subscribe({
      next: (res) => {
        this.productos.set(res.productos ?? []);
        this.loadingProductos.set(false);
      },
      error: () => {
        this.loadingProductos.set(false);
      },
    });
  }

  cargarPedidos(): void {
    this.tiendaService.getMisPedidos().subscribe({
      next: (res) => {
        this.pedidos.set(res.pedidos ?? []);
      },
    });
  }

  resolveImage(url: string | null): string | null {
    if (!url) return null;
    if (url.startsWith('/img/productos/prod_')) {
      return `${this.backendOrigin}${url}`;
    }
    return url;
  }

  agregarAlCarrito(prod: ProductoItem): void {
    const added = this.cartService.addItem(prod);
    if (!added) {
      this.feedbackType.set('error');
      this.feedbackMessage.set(`Alcanzaste el stock máximo disponible (${prod.stock}) para "${prod.nombre}".`);
      return;
    }

    this.addedProductId.set(prod.id);
    setTimeout(() => {
      if (this.addedProductId() === prod.id) {
        this.addedProductId.set(null);
      }
    }, 900);
  }

  confirmarCheckout(): void {
    const items = this.cartService.items().map((i) => ({ id: i.id, cantidad: i.cantidad }));
    if (items.length === 0) return;

    this.checkingOut.set(true);
    this.feedbackMessage.set(null);

    this.tiendaService
      .checkout({
        items,
        metodoPago: this.metodoPago(),
      })
      .subscribe({
        next: (res) => {
          this.checkingOut.set(false);
          this.cartService.clear();
          this.cartModalOpen.set(false);
          this.ticketGenerado.set(res);
          this.cargarProductos();
          this.cargarPedidos();
        },
        error: (err) => {
          this.checkingOut.set(false);
          this.feedbackType.set('error');
          this.feedbackMessage.set(err?.error?.message || 'No se pudo procesar tu compra.');
        },
      });
  }
}
