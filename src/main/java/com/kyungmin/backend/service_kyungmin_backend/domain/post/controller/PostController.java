package com.kyungmin.backend.service_kyungmin_backend.domain.post.controller;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostSearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostSearchResultDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.dto.PostUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.service.PostService;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 게시글 생성
    @PostMapping
    public PostDTO createPost(@RequestBody PostCreateDTO createDTO) {
        return postService.createPost(createDTO);
    }

    // 게시글 전체조회(검색 조건 포함)
    // 기본값: limit=10, offset=0
    @GetMapping
    public PostSearchResultDTO getPosts(
            @RequestParam(name = "communityId", required = false) Integer communityId,
            @RequestParam(name = "categoryId", required = false) Integer categoryId,
            @RequestParam(name = "userId", required = false) Integer userId,
            @RequestParam(name = "searchValue", required = false) String searchValue,
            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        PostSearchCriteriaDTO criteria = new PostSearchCriteriaDTO();
        criteria.setCommunityId(communityId);
        criteria.setCategoryId(categoryId);
        criteria.setUserId(userId);
        criteria.setSearchValue(searchValue);
        criteria.setLimit(limit);
        criteria.setOffset(offset);
        return postService.getPosts(criteria);
    }

    // 단일 게시글 조회
    @GetMapping("/{id}")
    public PostDTO getPost(
            @PathVariable("id") Integer id) {
        return postService.getPostById(id);
    }


    // 게시글 수정
    @PutMapping("/{id}")
    public PostDTO updatePost(
            @PathVariable("id") Integer id,
            @RequestBody PostUpdateDTO request) {
        return postService.updatePost(id, request);
    }

    // 게시글 삭제
    @DeleteMapping("/{id}")
    public void deletePost(
            @PathVariable("id") Integer id) {
        postService.deletePost(id);
    }

}