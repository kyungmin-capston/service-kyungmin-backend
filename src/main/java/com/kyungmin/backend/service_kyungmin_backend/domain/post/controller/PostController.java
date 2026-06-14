package com.kyungmin.backend.service_kyungmin_backend.domain.post.controller;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.service.PostService;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "Post", description = "게시글 API")
public class PostController {

    private final PostService postService;

    // 게시글 생성
    @PostMapping
    @Operation(summary = "게시글 생성", description = "새 게시글을 생성합니다.")
    public PostDTO createPost(@RequestBody PostCreateDTO createDTO) {
        return postService.createPost(createDTO);
    }

    // 게시글 전체조회(검색 조건 포함)
    // 기본값: limit=10, offset=0
    @GetMapping
    @Operation(summary = "게시글 목록 조회", description = "조건(communityId, categoryId, userId, searchValue)으로 게시글을 조회합니다. 기본값은 limit=10, offset=0 입니다.")
    public PostSearchResultDTO getPosts(
            @Parameter(description = "커뮤니티 ID", example = "1") @RequestParam(name = "communityId", required = false) Integer communityId,
            @Parameter(description = "카테고리 ID", example = "2") @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @Parameter(description = "작성자 사용자 ID", example = "3") @RequestParam(name = "userId", required = false) Integer userId,
            @Parameter(description = "검색어(제목/내용 LIKE 검색)", example = "강아지") @RequestParam(name = "searchValue", required = false) String searchValue,
            @Parameter(description = "정렬 방식(LATEST, OLDEST, MOST_LIKED)", example = "MOST_LIKED") @RequestParam(name = "sortType", defaultValue = "LATEST") SortTypeEnum sortType,
            @Parameter(description = "조회 개수", example = "10") @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @Parameter(description = "조회 시작 위치", example = "0") @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        PostSearchCriteriaDTO criteria = new PostSearchCriteriaDTO();
        criteria.setCommunityId(communityId);
        criteria.setCategoryId(categoryId);
        criteria.setUserId(userId);
        criteria.setSearchValue(searchValue);
        criteria.setSortType(sortType);
        criteria.setLimit(limit);
        criteria.setOffset(offset);
        return postService.getPosts(criteria);
    }

    // 단일 게시글 조회
    @GetMapping("/{id}")
    @Operation(summary = "게시글 단건 조회", description = "게시글 ID로 단건 조회합니다.")
    public PostDTO getPost(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Parameter(description = "현재 사용자 ID (내 반응 조회용)", example = "3") @RequestParam(name = "userId", required = false) Integer userId) {
        return postService.getPostById(id, userId);
    }

    // 게시글 수정
    @PutMapping("/{id}")
    @Operation(summary = "게시글 수정", description = "게시글 ID에 해당하는 게시글을 수정합니다.")
    public PostDTO updatePost(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @RequestBody PostUpdateDTO request) {
        return postService.updatePost(id, request);
    }

    // 게시글 삭제
    @DeleteMapping("/{id}")
    @Operation(summary = "게시글 삭제", description = "게시글 ID에 해당하는 게시글을 soft delete 처리합니다.")
    public void deletePost(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id) {
        postService.deletePost(id);
    }

    // 댓글 전체 조회
    @GetMapping("/{id}/comments")
    @Operation(summary = "댓글 전체 조회", description = "게시글 ID에 해당하는 댓글 목록을 작성순(오래된 순)으로 조회합니다.")
    public List<CommentDTO> getComments(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id) {
        return postService.getComments(id);
    }

    // 댓글 수정
    @PutMapping("/{id}/{comment_id}/comment")
    @Operation(summary = "댓글 수정", description = "게시글의 달린 댓글을 수정합니다.")
    public CommentDTO updateComment(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Parameter(description = "댓글 ID", example = "1") @PathVariable("comment_id") Integer commentId,
            @Valid @RequestBody CommentUpdateDTO updateDTO
    ) {
        return postService.updateComment(id, commentId, updateDTO);
    }

    // 댓글 작성
    @PostMapping("/{id}/comments")
    @Operation(summary = "댓글 작성", description = "게시글에 댓글을 작성합니다.")
    public CommentDTO createComment(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Valid @RequestBody CommentCreateDTO createDTO
    ) {
        return postService.createComment(id, createDTO);
    }

    // 댓글 삭제
    @DeleteMapping("/{id}/{comment_id}/comment")
    @Operation(summary = "댓글 삭제", description = "게시글의 댓글을 soft delete 처리합니다.")
    public void deleteComment(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Parameter(description = "댓글 ID", example = "1") @PathVariable("comment_id") Integer commentId
    ) {
        postService.deleteComment(id, commentId);
    }

    // 게시글 좋아요/싫어요 저장(유저-게시글 당 1개 반응 upsert)
    @PostMapping("/{id}/reactions")
    @Operation(summary = "게시글 반응 저장", description = "게시글에 LIKE/DISLIKE 반응을 저장합니다. (유저-게시글 당 1개 반응 upsert)")
    public PostReactionDTO upsertReaction(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Valid @RequestBody PostReactionUpsertDTO request
    ) {
        return postService.upsertPostReaction(id, request);
    }

    @DeleteMapping("/{id}/reactions")
    @Operation(summary = "게시글 반응 취소", description = "게시글에 등록한 LIKE/DISLIKE 반응을 삭제합니다.")
    public void deleteReaction(
            @Parameter(description = "게시글 ID", example = "1") @PathVariable("id") Integer id,
            @Parameter(description = "사용자 ID", example = "3") @RequestParam(name = "userId") Integer userId
    ) {
        postService.deletePostReaction(id, userId);
    }
    // 3일간 인기 게시글 조회
    @GetMapping("/popular")
    @Operation(summary = "3일간 인기 게시글 조회", description = "최근 3일간 생성된 게시글 중 좋아요 수 기준으로 인기 게시글을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "인기 게시글 목록 반환",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PostLikeDescListDTO.class))))
    public List<PostLikeDescListDTO> getPopularPosts(@Parameter(description = "조회 개수", example = "10") @RequestParam(name = "limit", defaultValue = "10") Integer limit,
                                                   @Parameter(description = "조회 시작 위치", example = "0") @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        return postService.getPopularPosts(limit, offset);
    }
}