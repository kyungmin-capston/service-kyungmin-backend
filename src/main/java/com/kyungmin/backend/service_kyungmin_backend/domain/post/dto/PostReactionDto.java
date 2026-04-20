package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostReactionDTO {
    private Integer id;
    private String type;
    private Integer postId;
    private Integer userId;
    private LocalDateTime createdAt;
}
