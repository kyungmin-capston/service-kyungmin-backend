package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunitySearchCriteriaDTO {
    private Integer regionId;
    private Integer regionDetailId;
    private String searchValue;
    private Integer limit;
    private Integer offset;
}

