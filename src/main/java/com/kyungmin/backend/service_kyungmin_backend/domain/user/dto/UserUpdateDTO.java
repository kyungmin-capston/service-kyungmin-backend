package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {
    private String userPassword;
    private String userNickname;
    @Size(max = 20, message = "region은 20자 이하여야 합니다.")
    private String region;
    @Size(max = 20, message = "regionDetail은 20자 이하여야 합니다.")
    private String regionDetail;
}
