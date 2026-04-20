package com.kyungmin.backend.service_kyungmin_backend.domain.post.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.service.PostService;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 게시글 생성
    @PostMapping
    public PostDto.Response createPost(@RequestBody PostDto.Request request) {
        return postService.createPost(request);
    }

    // 단일 게시글 조회
    @GetMapping("/{id}")
    public PostDto.Response getPost(
            @PathVariable("id") Integer id) {
        return postService.getPostById(id);
    }

    // 커뮤니티별 게시글 조회
    // api/posts/community/1?page=0&size=10
    // api/posts/community/1?page=0&size=10&sort=createdAt,desc 최신순
    // api/posts/community/1?page=0&size=10&sort=viewCount,desc 조회수순
    @GetMapping("/community/{communityId}")
    public Page<PostDto.Response> getPostsByCommunity(
            @PathVariable("communityId") Integer communityId,
            Pageable pageable) {
        return postService.getPostsByCommunityId(communityId, pageable);
    }

    // 카테고리별 게시글 조회
    // api/posts/category/1?page=0&size=10
    // api/posts/category/1?page=0&size=10&sort=createdAt,desc 최신순
    // api/posts/category/1?page=0&size=10&sort=viewCount,desc 조회수순
    @GetMapping("/category/{categoryId}")
    public Page<PostDto.Response> getPostsByCategory(
            @PathVariable("categoryId") Integer categoryId,
            Pageable pageable) {
        return postService.getPostsByCategoryId(categoryId, pageable);
    }

    // 유저별 게시글 조회
    @GetMapping("/user/{userId}")
    public Page<PostDto.Response> getPostsByUser(
            @PathVariable("userId") Integer userId,
            Pageable pageable) {
        return postService.getPostsByUserId(userId, pageable);
    }

    // 게시글 수정
    @PutMapping("/{id}")
    public PostDto.Response updatePost(
            @PathVariable("id") Integer id,
            @RequestBody PostDto.Request request) {
        return postService.updatePost(id, request);
    }

    // 게시글 삭제
    @DeleteMapping("/{id}")
    public void deletePost(
            @PathVariable("id") Integer id) {
        postService.deletePost(id);
    }

    // 게시글 검색
    // /api/posts/search?keyword=test&page=0&size=10 기본검색
    // /api/posts/search?communityId=1&keyword=test&page=0&size=10 커뮤니티 내 검색
    // /api/posts/search?categoryId=1&keyword=test&page=0&size=10 카테고리 내 검색
    @GetMapping("/search")
    public Page<PostDto.Response> searchPosts(
            @RequestParam(name = "communityId", required = false) Integer communityId,
            @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @RequestParam(name = "keyword") String keyword,
            Pageable pageable) {
        return postService.searchPosts(communityId, categoryId, keyword, pageable);
    }
}