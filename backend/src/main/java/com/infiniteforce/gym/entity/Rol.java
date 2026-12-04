package com.infiniteforce.gym.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Rol {
    ADMIN("admin"),
    ENTRENADOR("entrenador"),
    SOCIO("socio");

    private final String dbValue;

    public static Rol fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (Rol rol : values()) {
            if (rol.dbValue.equalsIgnoreCase(value.trim())) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol desconocido en base de datos: " + value);
    }
}
