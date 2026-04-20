package com.kyungmin.backend.service_kyungmin_backend.domain.user.mapper;

import org.mapstruct.Mapper;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toResponse(User user);
}
