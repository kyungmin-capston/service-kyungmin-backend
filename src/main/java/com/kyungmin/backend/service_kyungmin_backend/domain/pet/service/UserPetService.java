package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetMyListDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserPetService {

    private final UserPetRepository userPetRepository;
    private final UserRepository userRepository;
    private final UserPetMapper userPetMapper;
    // 반려동물 조회
     public UserPetDTO getPetDetail(Integer userPetId) {

        UserPet pet = userPetRepository
                .findByIdAndDeletedAtIsNull(userPetId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        return userPetMapper.toResponse(pet);
    }
    // 반려동물 생성
    public UserPetDTO createPet(UserPetCreateDTO userPetCreateDTO) {

        User user = userRepository.findByIdAndDeletedAtIsNull(userPetCreateDTO.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserPet pet = new UserPet();
        pet.setUser(user);
        pet.setPetName(userPetCreateDTO.getPetName());
        pet.setPetBirth(userPetCreateDTO.getPetBirth());
        pet.setPetImage(userPetCreateDTO.getPetImage());
        pet.setPetImageCrop(userPetCreateDTO.getPetImageCrop());
        pet.setPetWeight(userPetCreateDTO.getPetWeight());
        pet.setPetBreed(userPetCreateDTO.getPetBreed());
        pet.setPetAllergy(userPetCreateDTO.getPetAllergy());
        userPetRepository.save(pet);

        return userPetMapper.toResponse(pet);
    }

    // 반려동물 수정
    public UserPetDTO updatePet(Integer userPetId, UserPetUpdateDTO userPetUpdateDto) {
        UserPet pet = userPetRepository.findById(userPetId)
                .orElseThrow(() -> new IllegalArgumentException("UserPet not found"));
        pet.setPetName(userPetUpdateDto.getPetName());
        pet.setPetBirth(userPetUpdateDto.getPetBirth());
        pet.setPetImage(userPetUpdateDto.getPetImage());
        pet.setPetImageCrop(userPetUpdateDto.getPetImageCrop());
        pet.setPetWeight(userPetUpdateDto.getPetWeight());
        pet.setPetBreed(userPetUpdateDto.getPetBreed());
        pet.setPetAllergy(userPetUpdateDto.getPetAllergy());
        pet.setUpdatedAt(DateTimeConverter.now());

        return userPetMapper.toResponse(pet);
    }

    // 반려동물 삭제
    public void deletePet(Integer userPetId) {
        UserPet pet = userPetRepository.findById(userPetId)
                .orElseThrow(() -> new IllegalArgumentException("UserPet not found"));
        pet.setDeletedAt(DateTimeConverter.now());
    }

    // 내 반려동물 목록
    public List<UserPetMyListDTO> getMyPets(Integer userId) {
        return userPetRepository.findByUserIdAndDeletedAtIsNull(userId).stream().map(userPetMapper::toMyListResponse)
                .toList();
    }
}