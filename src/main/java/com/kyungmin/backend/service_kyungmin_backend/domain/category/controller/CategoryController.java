package com.kyungmin.backend.service_kyungmin_backend.domain.category.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
@Tag(name = "Category", description = "카테고리 API") // Swagger UI에서 보이는 이름과 설명
public class CategoryController {

    private final CategoryService categoryService;

    // ✅ 카테고리 생성
    @PostMapping
    @Operation(summary = "카테고리 생성", description = "새 카테고리를 생성합니다.")
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CategoryCreateDTO request) {
        CategoryDTO response = categoryService.createCategory(request);
        return ResponseEntity.ok(response);
    }

    // ✅ 카테고리 수정
    @PutMapping("/{categoryId}")
    @Operation(summary = "카테고리 수정", description = "기존 카테고리를 수정합니다.")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable("categoryId") Integer categoryId,
            @RequestBody CategoryUpdateDTO request) {

        CategoryDTO response = categoryService.updateCategory(categoryId, request);
        return ResponseEntity.ok(response);
    }

    // ✅ 카테고리 삭제
    @DeleteMapping("/{categoryId}")
    @Operation(summary = "카테고리 삭제", description = "기존 카테고리를 삭제합니다.")
    public ResponseEntity<Void> deleteCategory(@PathVariable("categoryId") Integer categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }

    // ✅ 커뮤니티별 카테고리 조회
    @GetMapping("/{communityId}/categories")
    @Operation(summary = "커뮤니티별 카테고리 조회", description = "특정 커뮤니티에 속한 모든 카테고리를 조회합니다.")
    public ResponseEntity<List<CategoryDTO>> getCategories(
            @RequestParam("communityId") Integer communityId) {

        List<CategoryDTO> response = categoryService.getCategoriesByCommunityId(communityId);
        return ResponseEntity.ok(response);
    }

    // ✅ 단건 조회
    @GetMapping("/{categoryId}")
    @Operation(summary = "카테고리 단건 조회", description = "특정 카테고리를 조회합니다.")
    public ResponseEntity<CategoryDTO> getCategory(
            @PathVariable("categoryId") Integer categoryId,
            @RequestParam("communityId") Integer communityId) {

        CategoryDTO response = categoryService.getCategory(categoryId, communityId);
        return ResponseEntity.ok(response);
    }
}