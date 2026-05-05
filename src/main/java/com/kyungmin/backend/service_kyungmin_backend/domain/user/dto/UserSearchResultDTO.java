package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserSearchResultDTO {
    private final List<UserDTO> users;
    private final long totalCount;
}

