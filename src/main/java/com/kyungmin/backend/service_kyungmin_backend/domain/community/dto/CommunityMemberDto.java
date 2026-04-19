package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

public class CommunityMemberDto {
    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "communityId는 필수입니다.")
        private Integer communityId;

        @NotNull(message = "userId는 필수입니다.")
        private Integer userId;

        @NotBlank(message = "rank는 필수입니다.")
        @Size(max = 10, message = "rank는 10자 이하여야 합니다.")
        private String rank;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Integer id;
        private Integer communityId;
        private Integer userId;
        private String rank;
    }
}
