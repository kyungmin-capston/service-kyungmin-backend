package com.kyungmin.backend.service_kyungmin_backend.domain.post.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.PostMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.CategoryRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.PostRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final CategoryRepository categoryRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    // 게시글 생성
    public PostDTO createPost(PostCreateDTO request) {
        Post post = new Post();
        post.setCategory(categoryRepository.getReferenceById(request.getCategoryId()));
        post.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
        post.setUser(userRepository.getReferenceById(request.getUserId()));
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImage(request.getImage());
        post.setViewCount(0);
        Post savedPost = postRepository.save(post);
        return postMapper.toResponse(savedPost);
    }

    // 게시글 단건 조회
    public PostDTO getPostById(int id) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        post.increaseViewCount();
        return postMapper.toResponse(post);
    }

    // 커뮤니티 게시글 조회
    public Page<PostDTO> getPostsByCommunityId(int communityId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByCommunity_IdAndDeletedAtIsNull(communityId, pageable);
        return postsPage.map(postMapper::toResponse);
    }

    // 카테고리별 게시글 조회
    public Page<PostDTO> getPostsByCategoryId(int categoryId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByCategory_IdAndDeletedAtIsNull(categoryId, pageable);
        return postsPage.map(postMapper::toResponse);
    }

    // 유저별 게시글 조회
    public Page<PostDTO> getPostsByUserId(int userId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByUser_IdAndDeletedAtIsNull(userId, pageable);
        return postsPage.map(postMapper::toResponse);
    }

    // 게시글 수정
    public PostDTO updatePost(int id, PostUpdateDTO request) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        post.setCategory(categoryRepository.getReferenceById(request.getCategoryId()));
        post.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImage(request.getImage());
        post.onUpdate();
        Post updatedPost = postRepository.save(post);
        return postMapper.toResponse(updatedPost);
    }

    // 게시글 삭제(soft delete)
    public void deletePost(int id) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        post.onDelete();
    }

    // 게시글 검색
    public Page<PostDTO> searchPosts(
            Integer communityId,
            Integer categoryId,
            String keyword,
            Pageable pageable) {
        // categoryId가 있으면 카테고리 범위 검색을 우선 적용
        if (categoryId != null) {
            Page<Post> postsPage = postRepository.searchByCategory(categoryId, keyword, pageable);
            return postsPage.map(postMapper::toResponse);
        }

        // communityId가 있으면 커뮤니티 범위 검색을 적용
        if (communityId != null) {
            Page<Post> postsPage = postRepository.searchByCommunity(communityId, keyword, pageable);
            return postsPage.map(postMapper::toResponse);
        }

        // 둘 다 없으면 전체 게시글 대상 검색
        Page<Post> postsPage = postRepository.searchByKeyword(keyword, pageable);
        return postsPage.map(postMapper::toResponse);
    }
}