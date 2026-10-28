package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

class UserPetWalkServiceTest {

    private final UserPetWalkRepository walkRepository = mock(UserPetWalkRepository.class);
    private final UserPetRepository petRepository = mock(UserPetRepository.class);
    private final UserPetWalkMapper walkMapper = mock(UserPetWalkMapper.class);
    private final UserPetWalkService service = new UserPetWalkService(walkRepository, petRepository, walkMapper);

    @Test
    void 종료_시각이_시작_시각보다_늦지_않으면_산책을_저장하지_않는다() {
        UserPetWalkCreateDTO request = request(1800, 3,
                LocalDateTime.of(2026, 10, 28, 10, 0),
                LocalDateTime.of(2026, 10, 28, 10, 0));

        assertThatThrownBy(() -> service.createWalk(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Walk endAt must be after startAt");

        verifyNoInteractions(walkRepository, petRepository, walkMapper);
    }

    @Test
    void 음수_거리나_평균속도는_산책을_저장하지_않는다() {
        UserPetWalkCreateDTO request = request(-1, 3,
                LocalDateTime.of(2026, 10, 28, 10, 0),
                LocalDateTime.of(2026, 10, 28, 10, 30));

        assertThatThrownBy(() -> service.createWalk(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Walk distance and average speed must not be negative");

        verifyNoInteractions(walkRepository, petRepository, walkMapper);
    }

    private UserPetWalkCreateDTO request(int distance, int averageSpeed, LocalDateTime startAt,
            LocalDateTime endAt) {
        return new UserPetWalkCreateDTO(7, distance, averageSpeed, startAt, endAt, null);
    }
}
