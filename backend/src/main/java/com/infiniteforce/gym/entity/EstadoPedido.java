package com.infiniteforce.gym.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EstadoPedido {
    PENDIENTE_DE_PAGO("Pendiente de Pago"),
    PAGADO("Pagado"),
    CANCELADO("Cancelado");

    private final String dbValue;

    public static EstadoPedido fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (EstadoPedido estado : values()) {
            if (estado.dbValue.equalsIgnoreCase(value.trim())) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de pedido desconocido: " + value);
    }
}
