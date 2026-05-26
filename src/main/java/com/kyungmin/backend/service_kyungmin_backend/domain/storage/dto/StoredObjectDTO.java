package com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto;

import java.io.InputStream;

public record StoredObjectDTO(InputStream stream, String contentType) {
}
