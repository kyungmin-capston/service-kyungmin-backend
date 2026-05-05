package com.kyungmin.backend.service_kyungmin_backend.domain.user.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserLoginDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserSearchCriteriaDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserSearchResultDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.mapper.UserMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private static final String DEFAULT_USER_PERMISSION = "USER";

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserSearchResultDTO getUsers(UserSearchCriteriaDTO criteria) {
        int limit = normalizeLimit(criteria.getLimit());
        int offset = normalizeOffset(criteria.getOffset());
        Pageable pageable = PageRequest.of(offset / limit, limit);

        Page<User> usersPage = userRepository.findUsers(
                criteria.getUserName(),
                criteria.getUserNickname(),
                criteria.getUserEmail(),
                criteria.getRegion(),
                criteria.getRegionDetail(),
                criteria.getSearchValue(),
                pageable
        );

        return new UserSearchResultDTO(
                usersPage.map(userMapper::toResponse).getContent(),
                usersPage.getTotalElements()
        );
    }

    public UserDTO getUserById(int id) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));
        return userMapper.toResponse(user);
    }

    public UserDTO signUp(UserCreateDTO request) {
        if (userRepository.existsByUserNameAndDeletedAtIsNull(request.getUserName())) {
            throw new RuntimeException("이미 사용 중인 userName입니다.");
        }

        if (userRepository.existsByUserNicknameAndDeletedAtIsNull(request.getUserNickname())) {
            throw new RuntimeException("이미 사용 중인 userNickname입니다.");
        }

        String encodedPassword = passwordEncoder.encode(request.getUserPassword());
        User user = new User();
        user.setUserName(request.getUserName());
        user.setUserPassword(encodedPassword);
        user.setUserNickname(request.getUserNickname());
        user.setUserEmail(request.getUserEmail());
        user.setUserPermission(DEFAULT_USER_PERMISSION);
        user.setRegion(request.getRegion());
        user.setRegionDetail(request.getRegionDetail());

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public UserDTO login(UserLoginDTO request) {
        User user = userRepository.findByUserNameAndDeletedAtIsNull(request.getUserName())
                .orElseThrow(() -> new RuntimeException("아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.getUserPassword(), user.getUserPassword())) {
            throw new RuntimeException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        return userMapper.toResponse(user);
    }

    public void deleteUser(int id) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        user.onDelete();
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 10;
        }
        return limit;
    }

    private int normalizeOffset(Integer offset) {
        if (offset == null || offset < 0) {
            return 0;
        }
        return offset;
    }
}

