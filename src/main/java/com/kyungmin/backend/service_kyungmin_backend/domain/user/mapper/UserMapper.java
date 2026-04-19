package com.kyungmin.backend.service_kyungmin_backend.domain.user.mapper;

import org.mapstruct.Mapper;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserDto;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto.Response toResponse(User user);
}
