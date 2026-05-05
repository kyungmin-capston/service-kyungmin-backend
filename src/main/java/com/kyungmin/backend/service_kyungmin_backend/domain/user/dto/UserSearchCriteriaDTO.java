package com.kyungmin.backend.service_kyungmin_backend.domain.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSearchCriteriaDTO {
    private String userName;
    private String userNickname;
    private String userEmail;
    private String region;
    private String regionDetail;
    private String searchValue;
    private Integer limit;
    private Integer offset;
}

