package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginDTO {
    @NotBlank(message = "userName은 필수입니다.")
    private String userName;

    @NotBlank(message = "userPassword는 필수입니다.")
    private String userPassword;
}
