package com.kyungmin.backend.service_kyungmin_backend.domain.post.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostSearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostSearchResultDTO;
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
                pageable);

        return new PostSearchResultDTO(
                postsPage.map(postMapper::toResponse).getContent(),
                postsPage.getTotalElements(),
                limit,
                offset);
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
}