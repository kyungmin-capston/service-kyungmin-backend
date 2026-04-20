package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostSearchCriteriaDTO {
    private Integer communityId;
    private Integer categoryId;
    private Integer userId;
    private String searchValue;
    private Integer limit = 10;
    private Integer offset = 0;
}
