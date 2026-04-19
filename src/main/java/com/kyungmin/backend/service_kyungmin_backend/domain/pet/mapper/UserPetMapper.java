package com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;

@Mapper(componentModel = "spring")
public interface UserPetMapper {

    @Mapping(target = "userId", source = "user.id")
    UserPetDto.Response toResponse(UserPet userPet);
}
