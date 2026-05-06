package com.kyungmin.backend.service_kyungmin_backend.domain.category.service;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.repository.CommunityRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.dto.CategoryUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.mapper.CategoryMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.category.repository.CategoryRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CommunityRepository communityRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    // 카테고리 생성
    public CategoryDTO createCategory(CategoryCreateDTO request) {

        if (categoryRepository.existsByNameAndCommunityId(request.getName(), request.getCommunityId())) {
            throw new RuntimeException("중복 카테고리");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(savedCategory);
    }

    // 카테고리 수정
    public CategoryDTO updateCategory(Integer id, CategoryUpdateDTO request) {
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("찾을 수 없는 카테고리입니다"));
                category.setCommunity(communityRepository.getReferenceById(request.getCommunityId()));
                category.setName(request.getName());
                Category updateCategory = categoryRepository.save(category);
                return categoryMapper.toResponse(updateCategory);
    }
    //카테고리 삭제
    public void deleteCategory(Integer id){
        Category category = categoryRepository.findById(id).orElseThrow(()->new RuntimeException("찾을 수 없는 카테고리입니다"));
        category.onDelete();
        categoryRepository.save(category);
    }   

    // 커뮤니티 ID 기준 조회 (List)
    public List<CategoryDTO> getCategoriesByCommunityId(Integer communityId) {
        return categoryRepository.findAllByCommunityIdAndDeletedAtIsNull(communityId)
                .stream().map(categoryMapper::toResponse).toList();
    }

    // 단건 조회 (ID + CommunityId)
    public CategoryDTO getCategory(Integer categoryId, Integer communityId) {
        Category category = categoryRepository.findByIdAndCommunityIdAndDeletedAtIsNull(categoryId, communityId)
                .orElseThrow(() -> new RuntimeException("찾을 수 없는 카테고리입니다"));
        return categoryMapper.toResponse(category);
    }

}