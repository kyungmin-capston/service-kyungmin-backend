package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class UserDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "userName은 필수입니다.")
        private String userName;

        @NotBlank(message = "userPassword는 필수입니다.")
        private String userPassword;

        @NotBlank(message = "userNickname은 필수입니다.")
        private String userNickname;

        private String userEmail;

        @NotBlank(message = "userPermission은 필수입니다.")
        private String userPermission;

        @Size(max = 20, message = "region은 20자 이하여야 합니다.")
        private String region;

        @Size(max = 20, message = "regionDetail은 20자 이하여야 합니다.")
        private String regionDetail;
    }
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private String userName;
        private String userNickname;
        private String userEmail;
        private String userPermission;
        private String region;
        private String regionDetail;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
    }
}
