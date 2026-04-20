package com.kyungmin.backend.service_kyungmin_backend.domain.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
}
