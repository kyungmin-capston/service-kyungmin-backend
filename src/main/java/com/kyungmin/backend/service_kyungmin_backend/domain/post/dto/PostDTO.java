package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostDTO {
    private Integer id;
    private Integer categoryId;
    private Integer communityId;
    private Integer userId;
    private String title;
    private String content;
    /** 첫 번째 이미지 URL (하위 호환). {@link #images} 사용 권장 */
    private String image;
    private List<String> images;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
