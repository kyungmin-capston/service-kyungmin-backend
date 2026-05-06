package com.kyungmin.backend.service_kyungmin_backend.domain.category.controller;




import com.kyungmin.backend.service_kyungmin_backend.domain.category.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.service.CategoryService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name="Category",description = "카테고리 API")
public class CategoryController {
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;
    //카테고리 생성
    
}