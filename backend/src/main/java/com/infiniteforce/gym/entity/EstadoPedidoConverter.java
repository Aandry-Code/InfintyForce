package com.infiniteforce.gym.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class EstadoPedidoConverter implements AttributeConverter<EstadoPedido, String> {

    @Override
    public String convertToDatabaseColumn(EstadoPedido attribute) {
        return attribute != null ? attribute.getDbValue() : null;
    }

    @Override
    public EstadoPedido convertToEntityAttribute(String dbData) {
        return EstadoPedido.fromDbValue(dbData);
    }
}
