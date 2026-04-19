package com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;

@Mapper(componentModel = "spring")
public interface UserPetWalkMapper {

    @Mapping(target = "petId", source = "pet.id")
    UserPetWalkDto.Response toResponse(UserPetWalk userPetWalk);
}
