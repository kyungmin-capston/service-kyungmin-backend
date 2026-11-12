package com.kyungmin.backend.service_kyungmin_backend.domain.image;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageCrop {
    private double x;
    private double y;
    private double width;
    private double height;
    private double aspectRatio;

    @JsonIgnore
    public boolean isValid() {
        return Double.isFinite(x)
                && Double.isFinite(y)
                && Double.isFinite(width)
                && Double.isFinite(height)
                && Double.isFinite(aspectRatio)
                && x >= 0 && y >= 0
                && width > 0 && height > 0 && aspectRatio > 0
                && x + width <= 1.000001
                && y + height <= 1.000001;
    }

    @Converter
    public static class JsonConverter implements AttributeConverter<ImageCrop, String> {
        private static final ObjectMapper MAPPER = new ObjectMapper();

        @Override
        public String convertToDatabaseColumn(ImageCrop crop) {
            if (crop == null) return null;
            if (!crop.isValid()) {
                throw new IllegalArgumentException("Invalid image crop metadata");
            }
            try {
                return MAPPER.writeValueAsString(crop);
            } catch (Exception exception) {
                throw new IllegalArgumentException("Unable to serialize image crop metadata", exception);
            }
        }

        @Override
        public ImageCrop convertToEntityAttribute(String value) {
            if (value == null || value.isBlank()) return null;
            try {
                ImageCrop crop = MAPPER.readValue(value, ImageCrop.class);
                if (!crop.isValid()) {
                    throw new IllegalArgumentException("Invalid stored image crop metadata");
                }
                return crop;
            } catch (Exception exception) {
                throw new IllegalArgumentException("Unable to deserialize image crop metadata", exception);
            }
        }
    }
}
