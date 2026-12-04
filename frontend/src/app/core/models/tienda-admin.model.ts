export interface ProductoItem {
  id: number;
  nombre: string;
  categoria: string;
  precio: number;
  stock: number;
  imagenUrl: string | null;
}

export interface ProductosListResponse {
  success: boolean;
  productos: ProductoItem[];
}

export interface CartItem {
  id: number;
  nombre: string;
  precio: number;
  stock: number;
  imagenUrl: string | null;
  cantidad: number;
}

export interface CheckoutRequest {
  items: { id: number; cantidad: number }[];
  metodoPago: string;
}

export interface TicketItemDetalle {
  productoId: number;
  nombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface CheckoutResponse {
  success: boolean;
  codigoTicket: string;
  total: number;
  metodoPago: string;
  fecha: string;
  socioNombre: string;
  items: TicketItemDetalle[];
}

export interface PedidoSocioItem {
  id: number;
  codigoTicket: string;
  total: number;
  metodoPago: string;
  estado: string;
  fecha: string;
}

export interface MisPedidosResponse {
  success: boolean;
  pedidos: PedidoSocioItem[];
}

export interface AdminMetricas {
  totalSocios: number;
  membresiasActivas: number;
  totalProductos: number;
  totalUnidadesStock: number;
  pedidosPendientes: number;
  ingresosRecaudados: number;
}

export interface UsuarioAdminItem {
  id: number;
  nombre: string;
  email: string;
  rol: string;
  membresiaTipo: string;
  membresiaEstado: string;
  fechaVencimiento: string;
}

export interface PedidoAdminItem {
  id: number;
  codigoTicket: string;
  socioNombre: string;
  socioEmail: string;
  total: number;
  metodoPago: string;
  estado: string;
  fecha: string;
}

export interface AdminDashboardResponse {
  success: boolean;
  metricas: AdminMetricas;
  usuarios: UsuarioAdminItem[];
  productos: ProductoItem[];
  pedidos: PedidoAdminItem[];
}

export interface RegistrarSocioRequest {
  nombre: string;
  email: string;
  password: string;
  rol: 'socio' | 'entrenador';
  tipoMembresia: 'Mensual' | 'Anual';
}

export interface RenovarMembresiaRequest {
  usuarioId: number;
  tipoMembresia: 'Mensual' | 'Anual';
}

export interface ActualizarStockRequest {
  productoId: number;
  stock: number;
}

export interface PedidoDetalleArticulo {
  nombre: string;
  categoria: string;
  imagenUrl: string | null;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface PedidoDetalleResponse {
  success: boolean;
  pedidoId: number;
  codigoTicket: string;
  estado: string;
  total: number;
  articulos: PedidoDetalleArticulo[];
}

export interface AdminActionResponse {
  success: boolean;
  message: string;
}

export interface CrearProductoResponse {
  success: boolean;
  message: string;
  producto: ProductoItem;
}
