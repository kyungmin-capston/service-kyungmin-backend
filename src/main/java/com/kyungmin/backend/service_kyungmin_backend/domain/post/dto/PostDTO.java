package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.type.PostReactionType;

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
    private String communityName;
    private String authorNickname;
    private String title;
    private String content;
    /** 첫 번째 이미지 URL (하위 호환). {@link #images} 사용 권장 */
    private String image;
    private List<String> images;
    private Integer viewCount;
    private Integer likeCount;
    private Integer dislikeCount;
    /** 요청 userId 기준 현재 사용자 반응 (없으면 null) */
    private PostReactionType myReactionType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
