package com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetMyListDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;

@Mapper(componentModel = "spring")
public interface UserPetMapper {

    @Mapping(target = "userId", source = "user.id")
    UserPetDTO toResponse(UserPet userPet);
    
    @Mapping(target = "userId", source = "user.id")
    UserPetMyListDTO toMyListResponse(UserPet userpet);
}
