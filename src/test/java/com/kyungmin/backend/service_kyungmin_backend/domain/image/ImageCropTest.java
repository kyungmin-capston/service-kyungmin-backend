package com.kyungmin.backend.service_kyungmin_backend.domain.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ImageCropTest {

    private final ImageCrop.JsonConverter converter = new ImageCrop.JsonConverter();

    @Test
    void serializesAndRestoresCropMetadata() {
        ImageCrop crop = new ImageCrop(0.1, 0.2, 0.5, 0.6, 1.5);

        ImageCrop restored = converter.convertToEntityAttribute(converter.convertToDatabaseColumn(crop));

        assertEquals(crop.getX(), restored.getX());
        assertEquals(crop.getY(), restored.getY());
        assertEquals(crop.getWidth(), restored.getWidth());
        assertEquals(crop.getHeight(), restored.getHeight());
        assertEquals(crop.getAspectRatio(), restored.getAspectRatio());
    }

    @Test
    void rejectsCropOutsideOriginalImageBounds() {
        ImageCrop crop = new ImageCrop(0.6, 0.2, 0.5, 0.6, 1.5);

        assertThrows(IllegalArgumentException.class, () -> converter.convertToDatabaseColumn(crop));
    }
}
