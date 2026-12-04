import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { environment } from '../../../environments/environment';
import {
  AdminMetricas,
  PedidoAdminItem,
  PedidoDetalleResponse,
  ProductoItem,
  UsuarioAdminItem,
} from '../../core/models/tienda-admin.model';
import { AdminService } from '../../core/services/admin.service';
import { AuthService } from '../../core/services/auth.service';

type AdminTab = 'socios' | 'inventario' | 'caja' | 'registro';
type RegistroSubTab = 'usuario' | 'producto';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [ReactiveFormsModule, DecimalPipe],
  templateUrl: './admin-dashboard.component.html',
})
export class AdminDashboardComponent implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  private readonly backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');

  readonly currentUser = this.authService.currentUser;
  readonly activeTab = signal<AdminTab>('socios');
  readonly registroSubTab = signal<RegistroSubTab>('usuario');
  readonly submitting = signal<boolean>(false);

  readonly metricas = signal<AdminMetricas>({
    totalSocios: 0,
    membresiasActivas: 0,
    totalProductos: 0,
    totalUnidadesStock: 0,
    pedidosPendientes: 0,
    ingresosRecaudados: 0,
  });
  readonly usuarios = signal<UsuarioAdminItem[]>([]);
  readonly productos = signal<ProductoItem[]>([]);
  readonly pedidos = signal<PedidoAdminItem[]>([]);

  readonly ticketSearch = signal<string>('');
  readonly filteredPedidos = computed(() => {
    const query = this.ticketSearch().trim().toLowerCase();
    if (!query) return this.pedidos();
    return this.pedidos().filter(
      (p) =>
        p.codigoTicket.toLowerCase().includes(query) ||
        p.socioNombre.toLowerCase().includes(query)
    );
  });

  readonly feedbackMessage = signal<string | null>(null);
  readonly feedbackType = signal<'success' | 'error'>('success');

  readonly selectedUsuarioRenovar = signal<UsuarioAdminItem | null>(null);
  readonly renovarTipo = signal<'Mensual' | 'Anual'>('Mensual');

  readonly selectedProductoStock = signal<ProductoItem | null>(null);
  readonly nuevoStockValor = signal<number>(0);

  readonly pedidoDetalleModal = signal<PedidoDetalleResponse | null>(null);

  readonly selectedImageFile = signal<File | null>(null);
  readonly imagePreviewUrl = signal<string | null>(null);

  readonly categorias = [
    'Suplementos',
    'Accesorios',
    'Bebidas',
    'Equipamiento',
    'Ropa Deportiva',
  ];

  readonly socioForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(72)]],
    rol: ['socio' as 'socio' | 'entrenador', [Validators.required]],
    tipoMembresia: ['Mensual' as 'Mensual' | 'Anual', [Validators.required]],
  });

  readonly productoForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(2)]],
    categoria: ['Suplementos', [Validators.required]],
    precio: [0, [Validators.required, Validators.min(0.1)]],
    stock: [10, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargarDashboard();
  }

  cargarDashboard(): void {
    this.adminService.getDashboard().subscribe({
      next: (res) => {
        this.metricas.set(res.metricas);
        this.usuarios.set(res.usuarios ?? []);
        this.productos.set(res.productos ?? []);
        this.pedidos.set(res.pedidos ?? []);
      },
      error: () => {
        this.showError('Error al cargar los datos administrativos.');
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

  abrirModalRenovar(u: UsuarioAdminItem): void {
    this.selectedUsuarioRenovar.set(u);
    this.renovarTipo.set('Mensual');
  }

  confirmarRenovacion(): void {
    const u = this.selectedUsuarioRenovar();
    if (!u) return;

    this.adminService
      .renovarMembresia({ usuarioId: u.id, tipoMembresia: this.renovarTipo() })
      .subscribe({
        next: (res) => {
          this.selectedUsuarioRenovar.set(null);
          this.showSuccess(res.message);
          this.cargarDashboard();
        },
        error: (err) => {
          this.showError(err?.error?.message || 'Error al renovar membresía.');
        },
      });
  }

  abrirModalStock(p: ProductoItem): void {
    this.selectedProductoStock.set(p);
    this.nuevoStockValor.set(p.stock);
  }

  confirmarStock(): void {
    const p = this.selectedProductoStock();
    if (!p) return;

    this.adminService
      .actualizarStock({ productoId: p.id, stock: Number(this.nuevoStockValor()) })
      .subscribe({
        next: (res) => {
          this.selectedProductoStock.set(null);
          this.showSuccess(res.message);
          this.cargarDashboard();
        },
        error: (err) => {
          this.showError(err?.error?.message || 'Error al actualizar stock.');
        },
      });
  }

  verArticulosPedido(pedidoId: number): void {
    this.adminService.getPedidoDetalle(pedidoId).subscribe({
      next: (res) => {
        this.pedidoDetalleModal.set(res);
      },
      error: (err) => {
        this.showError(err?.error?.message || 'No se pudo cargar el detalle del pedido.');
      },
    });
  }

  cobrarPedido(pedidoId: number, closeModal = false): void {
    this.adminService.cobrarPedido(pedidoId).subscribe({
      next: (res) => {
        if (closeModal) {
          this.pedidoDetalleModal.set(null);
        }
        this.showSuccess(res.message);
        this.cargarDashboard();
      },
      error: (err) => {
        this.showError(err?.error?.message || 'Error al cobrar pedido.');
      },
    });
  }

  cancelarPedido(pedidoId: number, closeModal = false): void {
    this.adminService.cancelarPedido(pedidoId).subscribe({
      next: (res) => {
        if (closeModal) {
          this.pedidoDetalleModal.set(null);
        }
        this.showSuccess(res.message);
        this.cargarDashboard();
      },
      error: (err) => {
        this.showError(err?.error?.message || 'Error al cancelar ticket.');
      },
    });
  }

  registrarSocio(): void {
    if (this.socioForm.invalid) {
      this.showError('Verifica todos los campos del formulario de usuario.');
      return;
    }

    this.submitting.set(true);
    this.adminService.registrarSocio(this.socioForm.getRawValue()).subscribe({
      next: (res) => {
        this.submitting.set(false);
        this.showSuccess(res.message);
        this.socioForm.reset({
          nombre: '',
          email: '',
          password: '',
          rol: 'socio',
          tipoMembresia: 'Mensual',
        });
        this.cargarDashboard();
      },
      error: (err) => {
        this.submitting.set(false);
        this.showError(err?.error?.message || 'Error al registrar usuario.');
      },
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    if (!file) {
      this.selectedImageFile.set(null);
      this.imagePreviewUrl.set(null);
      return;
    }

    if (file.size > 3 * 1024 * 1024) {
      this.showError('La imagen supera el límite de 3 MB.');
      input.value = '';
      this.selectedImageFile.set(null);
      this.imagePreviewUrl.set(null);
      return;
    }

    this.selectedImageFile.set(file);
    const reader = new FileReader();
    reader.onload = () => {
      this.imagePreviewUrl.set(reader.result as string);
    };
    reader.readAsDataURL(file);
  }

  crearProducto(): void {
    if (this.productoForm.invalid) {
      this.showError('Completa correctamente los datos del producto.');
      return;
    }

    const raw = this.productoForm.getRawValue();
    const formData = new FormData();
    formData.append('nombre', raw.nombre.trim());
    formData.append('categoria', raw.categoria);
    formData.append('precio', String(raw.precio));
    formData.append('stock', String(raw.stock));

    const file = this.selectedImageFile();
    if (file) {
      formData.append('imagen', file);
    }

    this.submitting.set(true);
    this.adminService.crearProducto(formData).subscribe({
      next: (res) => {
        this.submitting.set(false);
        this.showSuccess(res.message);
        this.productoForm.reset({
          nombre: '',
          categoria: 'Suplementos',
          precio: 0,
          stock: 10,
        });
        this.selectedImageFile.set(null);
        this.imagePreviewUrl.set(null);
        this.cargarDashboard();
      },
      error: (err) => {
        this.submitting.set(false);
        this.showError(err?.error?.message || 'Error al crear producto.');
      },
    });
  }

  logout(): void {
    this.authService.logout();
  }

  private showSuccess(msg: string): void {
    this.feedbackType.set('success');
    this.feedbackMessage.set(msg);
  }

  private showError(msg: string): void {
    this.feedbackType.set('error');
    this.feedbackMessage.set(msg);
  }
}
