package com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.PetWalkPoint;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;

@Mapper(componentModel = "spring")
public interface UserPetWalkMapper {

    @Mapping(target = "petId", source = "pet.id")
    @Mapping(target = "level", ignore = true)
    @Mapping(target = "estimatedCaloriesKcal", ignore = true)
    UserPetWalkDTO toResponse(UserPetWalk userPetWalk);

    @Mapping(target = "walkId", source = "id")
    @Mapping(target = "petId", source = "pet.id")
    @Mapping(target = "level", ignore = true)
    @Mapping(target = "estimatedCaloriesKcal", ignore = true)
    UserPetWalkDetailDTO toDetailResponse(UserPetWalk userPetWalk);

    PetWalkPointDTO toPointResponse(PetWalkPoint petWalkPoint);
}
