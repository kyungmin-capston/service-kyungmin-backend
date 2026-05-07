package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserFindIdResponseDTO {
    private String userName;
    private LocalDateTime createdAt;
}
