package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserFindIdRequestDTO {
    @NotBlank(message = "userEmail은 필수입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String userEmail;
}
