package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.kyungmin.backend.service_kyungmin_backend.common.validation.ValidPassword;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {
    @ValidPassword
    private String userPassword;
    private String userNickname;
    private String profileImage;
    @Size(max = 20, message = "region은 20자 이하여야 합니다.")
    private String region;
    @Size(max = 20, message = "regionDetail은 20자 이하여야 합니다.")
    private String regionDetail;
}
