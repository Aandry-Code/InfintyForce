import { Injectable, computed, signal } from '@angular/core';
import { CartItem, ProductoItem } from '../models/tienda-admin.model';

const CART_STORAGE_KEY = 'infinite_force_cart';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly itemsSignal = signal<CartItem[]>(this.loadFromStorage());

  readonly items = this.itemsSignal.asReadonly();

  readonly totalItems = computed(() =>
    this.itemsSignal().reduce((acc, item) => acc + item.cantidad, 0)
  );

  readonly totalPrice = computed(() =>
    this.itemsSignal().reduce((acc, item) => acc + item.precio * item.cantidad, 0)
  );

  addItem(producto: ProductoItem): boolean {
    const current = this.itemsSignal();
    const existing = current.find((i) => i.id === producto.id);
    if (existing) {
      if (existing.cantidad >= producto.stock) {
        return false;
      }
      this.updateAndSave(
        current.map((i) =>
          i.id === producto.id ? { ...i, cantidad: i.cantidad + 1, stock: producto.stock } : i
        )
      );
      return true;
    }

    if (producto.stock <= 0) {
      return false;
    }

    this.updateAndSave([
      ...current,
      {
        id: producto.id,
        nombre: producto.nombre,
        precio: Number(producto.precio),
        stock: producto.stock,
        imagenUrl: producto.imagenUrl,
        cantidad: 1,
      },
    ]);
    return true;
  }

  increment(id: number): void {
    this.updateAndSave(
      this.itemsSignal().map((i) =>
        i.id === id && i.cantidad < i.stock ? { ...i, cantidad: i.cantidad + 1 } : i
      )
    );
  }

  decrement(id: number): void {
    this.updateAndSave(
      this.itemsSignal()
        .map((i) => (i.id === id ? { ...i, cantidad: i.cantidad - 1 } : i))
        .filter((i) => i.cantidad > 0)
    );
  }

  remove(id: number): void {
    this.updateAndSave(this.itemsSignal().filter((i) => i.id !== id));
  }

  clear(): void {
    this.updateAndSave([]);
  }

  private updateAndSave(next: CartItem[]): void {
    this.itemsSignal.set(next);
    try {
      localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(next));
    } catch {
      // Ignore storage quota errors
    }
  }

  private loadFromStorage(): CartItem[] {
    try {
      const raw = localStorage.getItem(CART_STORAGE_KEY);
      if (!raw) return [];
      const parsed = JSON.parse(raw);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }
}
