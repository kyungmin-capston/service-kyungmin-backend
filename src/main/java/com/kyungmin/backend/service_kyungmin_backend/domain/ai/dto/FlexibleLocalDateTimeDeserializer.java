package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;

public class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    public static LocalDateTime parse(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException dateTimeException) {
            try {
                return LocalDate.parse(value).atStartOfDay();
            } catch (DateTimeParseException dateException) {
                throw new IllegalArgumentException("date must be yyyy-MM-dd or yyyy-MM-dd'T'HH:mm:ss", dateException);
            }
        }
    }

    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String value = parser.getValueAsString();
        if (value == null) {
            throw JsonMappingException.from(parser, "date must be a string in yyyy-MM-dd or yyyy-MM-dd'T'HH:mm:ss format");
        }
        try {
            return parse(value);
        } catch (IllegalArgumentException exception) {
            throw JsonMappingException.from(parser, exception.getMessage(), exception);
        }
    }
}
