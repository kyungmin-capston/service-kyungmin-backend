package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "인기 게시글 조회 응답")
public class PostLikeDescListDTO {
    @Schema(description = "게시글 ID", example = "1")
    private Integer id;
    
    @Schema(description = "게시글 제목", example = "강아지 산책 모임")
    private String title;

    @Schema(description = "작성자 닉네임", example = "happydog")
    private String nickname;

    @Schema(description = "조회수", example = "123")
    private Integer viewCount;

    @Schema(description = "좋아요 수", example = "45")
    private Integer likeCount;
}
