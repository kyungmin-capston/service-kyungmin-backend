package com.kyungmin.backend.service_kyungmin_backend.domain.post.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Category;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.mapper.PostMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.repository.PostRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PostServiceimpl implements PostService {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final EntityManager entityManager;

    @Override
    public PostDto.Response createPost(PostDto.Request request) {
        Post post = new Post();
        post.setCategory(entityManager.getReference(Category.class, request.getCategoryId()));
        post.setCommunity(entityManager.getReference(Community.class, request.getCommunityId()));
        post.setUser(entityManager.getReference(User.class, request.getUserId()));
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImage(request.getImage());
        post.setViewCount(0);
        Post savedPost = postRepository.save(post);
        return postMapper.toResponse(savedPost);
    }

    // 게시글 ?�건 조회, 권한 체크
    @Override
    public PostDto.Response getPostById(Integer id, Integer userId) {
        Post post = postRepository.findByIdAndUser_IdAndDeletedAtIsNull(id, userId)
                .orElseThrow(() -> new RuntimeException("게시글??찾을 ???�습?�다."));
        return postMapper.toResponse(post);
    } // 커�??�티�?게시글 조회

    @Override
    public Page<PostDto.Response> getPostsByCommunityId(Integer communityId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByCommunity_IdAndDeletedAtIsNull(communityId, pageable);
        return postsPage.map(postMapper::toResponse);
    }

    // 카테고리�?게시글 조회
    @Override
    public Page<PostDto.Response> getPostsByCategoryId(Integer categoryId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByCategory_IdAndDeletedAtIsNull(categoryId, pageable);
        return postsPage.map(postMapper::toResponse);
    } // ?��?�?게시글 조회

    @Override
    public Page<PostDto.Response> getPostsByUserId(Integer userId, Pageable pageable) {
        Page<Post> postsPage = postRepository.findByUser_IdAndDeletedAtIsNull(userId, pageable);
        return postsPage.map(postMapper::toResponse);
    } // 게시글 ?�정, 권한 체크

    @Override
    public PostDto.Response updatePost(Integer id, Integer userId, PostDto.Request request) {
        Post post = postRepository.findByIdAndUser_IdAndDeletedAtIsNull(id, userId)
                .orElseThrow(() -> new RuntimeException("게시글??찾을 ???�습?�다."));
        post.setCategory(entityManager.getReference(Category.class, request.getCategoryId()));

        post.setCommunity(entityManager.getReference(Community.class, request.getCommunityId()));

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setImage(request.getImage());
        Post updatedPost = postRepository.save(post);
        return postMapper.toResponse(updatedPost);
    } // 게시글 ??��, 권한 체크

    @Override

    public void deletePost(Integer id, Integer userId) {
        Post post = postRepository.findByIdAndUser_IdAndDeletedAtIsNull(id, userId)
                .orElseThrow(() -> new RuntimeException("게시글??찾을 ???�습?�다."));

        post.onDelete(); // deletedAt ?�드 ?�데?�트
    }
}
