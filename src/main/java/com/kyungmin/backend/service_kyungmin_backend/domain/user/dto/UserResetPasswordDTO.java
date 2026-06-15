package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.kyungmin.backend.service_kyungmin_backend.common.validation.ValidPassword;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserResetPasswordDTO {
    @NotBlank(message = "userName은 필수입니다.")
    private String userName;

    @NotBlank(message = "userEmail은 필수입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String userEmail;

    @NotBlank(message = "newPassword는 필수입니다.")
    @ValidPassword
    private String newPassword;
}

