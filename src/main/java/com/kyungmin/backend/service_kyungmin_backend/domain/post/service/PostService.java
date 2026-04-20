package com.kyungmin.backend.service_kyungmin_backend.domain.post.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDto;

public interface PostService { // 게시글 ?�성
    PostDto.Response createPost(PostDto.Request request); // 게시글 ?�건 조회, 권한 체크

    PostDto.Response getPostById(Integer id); // 커�??�티�?게시글 조회

    Page<PostDto.Response> getPostsByCommunityId(Integer communityId, Pageable pageable); // 카테고리�?게시글 조회

    Page<PostDto.Response> getPostsByCategoryId(Integer categoryId, Pageable pageable); // ?��?�?게시글 조회

    Page<PostDto.Response> getPostsByUserId(Integer userId, Pageable pageable); // 게시글 ?�정, 권한 체크

    PostDto.Response updatePost(Integer id, PostDto.Request request); // 게시글 ??��, 권한 체크

    void deletePost(Integer id);//게시글 삭제,soft delete

    Page<PostDto.Response> searchPosts(Integer communityId, Integer categoryId, String keyword, Pageable pageable); // 게시글 검색(제목, 내용)
}