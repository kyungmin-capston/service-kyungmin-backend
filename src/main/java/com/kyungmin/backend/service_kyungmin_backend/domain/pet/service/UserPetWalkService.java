package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSavePointRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.PetWalkPoint;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserPetWalkService {

    private final UserPetWalkRepository userPetWalkRepository;
    private final UserPetRepository userPetRepository;
    private final UserPetWalkMapper userPetWalkMapper;

    public UserPetWalkDTO createWalk(UserPetWalkCreateDTO dto) {
        if (dto == null || dto.getPetId() == null || dto.getDistance() == null
                || dto.getAverageSpeed() == null || dto.getStartAt() == null || dto.getEndAt() == null) {
            throw new IllegalArgumentException("Required walk fields must not be null");
        }
        if (dto.getDistance() < 0 || dto.getAverageSpeed() < 0) {
            throw new IllegalArgumentException("Walk distance and average speed must not be negative");
        }
        if (!dto.getEndAt().isAfter(dto.getStartAt())) {
            throw new IllegalArgumentException("Walk endAt must be after startAt");
        }

        UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(dto.getPetId())
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        UserPetWalk walk = new UserPetWalk();
        walk.setPet(pet);
        walk.setDistance(dto.getDistance());
        walk.setAverageSpeed(dto.getAverageSpeed());
        walk.setStartAt(dto.getStartAt());
        walk.setEndAt(dto.getEndAt());
        walk.setWalkDate(dto.getWalkDate() != null ? dto.getWalkDate() : dto.getStartAt().toLocalDate());

        userPetWalkRepository.save(walk);
        return userPetWalkMapper.toResponse(walk);
    }

    public PetWalkPointDTO savePoint(Integer walkId, PetWalkSavePointRequestDTO dto) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        PetWalkPoint point = new PetWalkPoint();
        point.setLatitude(dto.getLatitude());
        point.setLongitude(dto.getLongitude());
        point.setAccuracy(dto.getAccuracy());
        walk.addPoint(point);

        userPetWalkRepository.save(walk);
        return toPointDto(point);
    }

    @Transactional(readOnly = true)
    public PetWalkResponseDTO getWalk(Integer walkId) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        return toWalkResponse(walk);
    }

    @Transactional(readOnly = true)
    public List<UserPetWalkDTO> getWalksByPetId(Integer petId) {
        return userPetWalkRepository.findByPetId(petId).stream()
                .map(userPetWalkMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserPetWalkDTO> getWalksByPetIdAndDate(Integer petId, LocalDateTime date) {
        if (date == null) {
            throw new IllegalArgumentException("date is required");
        }
        return userPetWalkRepository.findByPetIdAndWalkDateOrderByStartAtAsc(petId, date.toLocalDate()).stream()
                .map(userPetWalkMapper::toResponse)
                .collect(Collectors.toList());
    }

    private PetWalkResponseDTO toWalkResponse(UserPetWalk walk) {
        PetWalkResponseDTO response = new PetWalkResponseDTO();
        response.setWalkId(walk.getId());
        response.setPetId(walk.getPet().getId());
        response.setDistance(walk.getDistance());
        response.setAverageSpeed(walk.getAverageSpeed());
        response.setStartAt(walk.getStartAt());
        response.setEndAt(walk.getEndAt());
        response.setWalkDate(walk.getWalkDate());
        response.setPoints(walk.getPoints().stream().map(this::toPointDto).collect(Collectors.toList()));
        return response;
    }

    private PetWalkPointDTO toPointDto(PetWalkPoint point) {
        return new PetWalkPointDTO(point.getId(), point.getLatitude(), point.getLongitude(), point.getAccuracy());
    }
}
