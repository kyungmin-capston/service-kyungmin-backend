package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityDTO {
    private Integer id;
    private String communityName;
    private Integer regionId;
    private String simpleIntroduce;
    private String introduce;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
