package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityMemberCreateDTO {
    @NotNull(message = "communityId는 필수입니다.")
    private Integer communityId;

    @NotNull(message = "userId는 필수입니다.")
    private Integer userId;

    @NotBlank(message = "rank는 필수입니다.")
    @Size(max = 10, message = "rank는 10자 이하여야 합니다.")
    private String rank;
}
