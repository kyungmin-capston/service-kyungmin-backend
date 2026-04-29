package com.kyungmin.backend.service_kyungmin_backend.domain.post.type;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PostReactionType {
    LIKE,
    DISLIKE;

    @JsonCreator
    public static PostReactionType from(String value) {
        if (value == null) {
            return null;
        }
        return PostReactionType.valueOf(value.trim().toUpperCase());
    }
}

