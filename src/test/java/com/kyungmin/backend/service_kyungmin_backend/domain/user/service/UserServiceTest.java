package com.kyungmin.backend.service_kyungmin_backend.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.dto.UserUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.mapper.UserMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("프로필 이미지 object key를 사용자 정보에 저장한다")
    void updatesProfileImage() {
        int userId = 7;
        String imageKey = "images/profile/7.png";
        User user = new User();
        user.setId(userId);
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setProfileImage(imageKey);
        UserDTO response = new UserDTO();
        response.setId(userId);
        response.setProfileImage(imageKey);

        when(userRepository.findByIdAndDeletedAtIsNull(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        UserDTO result = userService.updateUserInfo(userId, updateDTO);

        assertThat(user.getProfileImage()).isEqualTo(imageKey);
        assertThat(result.getProfileImage()).isEqualTo(imageKey);
        verify(userRepository).save(user);
    }
}
