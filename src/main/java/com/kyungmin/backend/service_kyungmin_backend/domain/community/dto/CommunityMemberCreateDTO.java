package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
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

}
