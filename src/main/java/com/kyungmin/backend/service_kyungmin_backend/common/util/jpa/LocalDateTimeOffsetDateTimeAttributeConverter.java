package com.kyungmin.backend.service_kyungmin_backend.common.util.jpa;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LocalDateTimeOffsetDateTimeAttributeConverter
        implements AttributeConverter<LocalDateTime, OffsetDateTime> {

    @Override
    public OffsetDateTime convertToDatabaseColumn(LocalDateTime attribute) {
        return DateTimeConverter.toOffsetDateTime(attribute);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(OffsetDateTime dbData) {
        return DateTimeConverter.toLocalDateTime(dbData);
    }
}

