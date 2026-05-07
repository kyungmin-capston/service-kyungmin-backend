package com.kyungmin.backend.service_kyungmin_backend.domain.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

public interface UserRepository extends JpaRepository<User, Integer>, UserCustomRepository {
    Optional<User> findByIdAndDeletedAtIsNull(Integer id);
    Optional<User> findByUserNameAndDeletedAtIsNull(String userName);
    Optional<User> findByUserEmailAndDeletedAtIsNull(String userEmail);
    Optional<User> findByUserNameAndUserEmailAndDeletedAtIsNull(String userName, String userEmail);
    boolean existsByUserNameAndDeletedAtIsNull(String userName);
    boolean existsByUserNicknameAndDeletedAtIsNull(String userNickname);

    boolean existsByUserNicknameAndDeletedAtIsNullAndIdNot(String userNickname, Integer id);
}
