package com.infiniteforce.gym.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class RolConverter implements AttributeConverter<Rol, String> {

    @Override
    public String convertToDatabaseColumn(Rol attribute) {
        return attribute != null ? attribute.getDbValue() : null;
    }

    @Override
    public Rol convertToEntityAttribute(String dbData) {
        return Rol.fromDbValue(dbData);
    }
}
