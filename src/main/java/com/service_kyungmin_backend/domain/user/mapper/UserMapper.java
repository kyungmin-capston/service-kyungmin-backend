package com.service_kyungmin_backend.domain.user.mapper;

import org.mapstruct.Mapper;

import com.service_kyungmin_backend.domain.user.dto.UserDto;
import com.service_kyungmin_backend.domain.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto.Response toResponse(User user);
}
