package com.kyungmin.backend.service_kyungmin_backend.domain.user.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

public interface UserCustomRepository {
    Page<User> findUsers(
            String userName,
            String userNickname,
            String userEmail,
            String region,
            String regionDetail,
            String searchValue,
            Pageable pageable
    );
}

