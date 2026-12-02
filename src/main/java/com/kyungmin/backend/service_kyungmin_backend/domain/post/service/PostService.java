package com.kyungmin.backend.service_kyungmin_backend.domain.post.service;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.*;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.CommentMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.PostReactionMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.repository.CategoryRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Comment;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.PostReaction;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.PostMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.PostRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.type.PostReactionType;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.CommentRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.PostReactionRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.util.PostImageStorageUtil;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.service.S3StorageService;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final CategoryRepository categoryRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final PostReactionRepository postReactionRepository;
    private final PostReactionMapper postReactionMapper;
    private final S3StorageService s3StorageService;

    // 게시글 생성
    public PostDTO createPost(PostCreateDTO request) {
        Post post = new Post();
        post.setCategory(categoryRepository.getReferenceById(request.getCategoryId()));
        post.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
        post.setUser(userRepository.getReferenceById(request.getUserId()));
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImage(PostImageStorageUtil.serialize(
                PostImageStorageUtil.mergeRequestImages(request.getImages(), request.getImage())));
        post.setViewCount(0);
        Post savedPost = postRepository.save(post);
        return toPostDto(savedPost, null);
    }

    // 게시글 단건 조회
    public PostDTO getPostById(int id, Integer userId) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        post.increaseViewCount();
        return toPostDto(post, userId);
    }

    // 게시글 전체조회(조건 검색 포함)
    public PostSearchResultDTO getPosts(PostSearchCriteriaDTO criteria) {
        int limit = normalizeLimit(criteria.getLimit());
        int offset = normalizeOffset(criteria.getOffset());
        Pageable pageable = PageRequest.of(offset / limit, limit);

        Page<Post> postsPage = postRepository.findPosts(
                criteria.getCommunityId(),
                criteria.getCategoryId(),
                criteria.getUserId(),
                criteria.getSearchValue(),
                criteria.getSortType(),
                pageable);

        return new PostSearchResultDTO(
                postsPage.map(post -> toPostDto(post, null)).getContent(),
                postsPage.getTotalElements()
                );
    }

    // 게시글 수정
    public PostDTO updatePost(int id, PostUpdateDTO request) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        post.setCategory(categoryRepository.getReferenceById(request.getCategoryId()));
        post.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        List<String> previousKeys = PostImageStorageUtil.parse(post.getImage());
        List<String> nextKeys = PostImageStorageUtil.mergeRequestImages(
                request.getImages(), request.getImage());
        previousKeys.stream()
                .filter(key -> !nextKeys.contains(key))
                .forEach(key -> s3StorageService.deleteObjectsIfStored(List.of(key)));
        post.setImage(PostImageStorageUtil.serialize(nextKeys));
        post.onUpdate();
        Post updatedPost = postRepository.save(post);
        return toPostDto(updatedPost, null);
    }

    // 게시글 삭제(soft delete)
    public void deletePost(int id) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        s3StorageService.deleteObjectsIfStored(PostImageStorageUtil.parse(post.getImage()));
        post.onDelete();
    }
    // 게시글 전체조회(검색 조건 포함)
     // 기본값: limit=10, offset=0
    private PostDTO toPostDto(Post post, Integer userId) {
        PostDTO dto = postMapper.toResponse(post);
        var resolved = s3StorageService.resolveImageUrls(PostImageStorageUtil.parse(dto.getImage()));
        dto.setImages(resolved);
        dto.setImage(resolved.isEmpty() ? null : resolved.get(0));
        dto.setCommunityName(post.getCommunity().getCommunityName());
        dto.setAuthorNickname(post.getUser().getUserNickname());
        dto.setLikeCount(postReactionRepository.countByPostIdAndType(post.getId(), PostReactionType.LIKE));
        dto.setDislikeCount(postReactionRepository.countByPostIdAndType(post.getId(), PostReactionType.DISLIKE));
        if (userId != null) {
            postReactionRepository.findByPostIdAndUserId(post.getId(), userId)
                    .ifPresentOrElse(
                            reaction -> dto.setMyReactionType(reaction.getType()),
                            () -> dto.setMyReactionType(null));
        }
        return dto;
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 10;
        }
        return limit;
    }

    private int normalizeOffset(Integer offset) {
        if (offset == null || offset < 0) {
            return 0;
        }
        return offset;
    }

    /**
     * 댓글 전체 조회
     * @param id 게시글 ID
     * @return List<CommentDTO> 댓글 목록
     */
    public List<CommentDTO> getComments(int id) {
        postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        return commentRepository.findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(id).stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * 댓글 수정
     * @param postId 게시글 ID
     * @param commentId 댓글 ID
     * @param request 수정 요청 DTO
     * @return CommentDTO 수정된 댓글
     */
    public CommentDTO updateComment(int postId, int commentId, CommentUpdateDTO request) {
        postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        Comment comment = commentRepository.findByIdAndPostIdAndDeletedAtIsNull(commentId, postId)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        comment.updateComment(request.getComment());
        Comment updatedComment = commentRepository.save(comment);
        return commentMapper.toResponse(updatedComment);
    }

    /**
     * 댓글 작성
     * @param postId 게시글 ID
     * @param request 댓글 작성 요청 DTO
     * @return CommentDTO 생성된 댓글
     */
    public CommentDTO createComment(int postId, CommentCreateDTO request) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        Comment parentComment = null;
        if (request.getParentCommentId() != null) {
            parentComment = commentRepository.findByIdAndPostIdAndDeletedAtIsNull(request.getParentCommentId(), postId)
                    .orElseThrow(() -> new RuntimeException("부모 댓글을 찾을 수 없습니다."));
        }

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(userRepository.getReferenceById(request.getUserId()));
        comment.setParentComment(parentComment);
        comment.setComment(request.getComment());

        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponse(savedComment);
    }

    /**
     * 댓글 삭제(soft delete)
     * @param postId 게시글 ID
     * @param commentId 댓글 ID
     */
    public void deleteComment(int postId, int commentId) {
        postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        Comment comment = commentRepository.findByIdAndPostIdAndDeletedAtIsNull(commentId, postId)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        comment.onDelete();
    }
    
    public PostReactionDTO upsertPostReaction(int postId, PostReactionUpsertDTO request) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        User user = userRepository.getReferenceById(request.getUserId());

        PostReaction reaction = postReactionRepository
                .findByPostIdAndUserId(postId, request.getUserId())
                .orElseGet(PostReaction::new);
        reaction.setPost(post);
        reaction.setUser(user);
        reaction.setType(request.getType());

        PostReaction saved = postReactionRepository.save(reaction);
        return postReactionMapper.toResponse(saved);
    }

    public void deletePostReaction(int postId, int userId) {
        postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        postReactionRepository.findByPostIdAndUserId(postId, userId)
                .ifPresent(postReactionRepository::delete);
    }
    //3일간 인기 게시글 조회
    public List<PostLikeDescListDTO> getPopularPosts(int limit, int offset) {
        LocalDateTime threeDaysAgo = DateTimeConverter.now().minusDays(3);
        int page = offset / limit;
        Pageable pageable = PageRequest.of(page, limit);

        return postRepository.findPopularPostsWithReactionCount(threeDaysAgo, pageable)
                .stream()
                .map(post -> {
                    PostLikeDescListDTO dto = new PostLikeDescListDTO();
                    dto.setId(post.getId());
                    dto.setTitle(post.getTitle());
                    dto.setNickname(post.getUser().getUserNickname());
                    dto.setViewCount(post.getViewCount());
                    dto.setLikeCount(postReactionRepository.countByPostIdAndType(post.getId(), PostReactionType.LIKE));
                    return dto;
                })
                .collect(Collectors.toList());
    }
}