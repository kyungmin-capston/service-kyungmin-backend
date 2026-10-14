package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSummaryResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

@ExtendWith(MockitoExtension.class)
class UserPetWalkServiceTest {

    @Mock
    private UserPetWalkRepository walkRepository;
    @Mock
    private UserPetRepository petRepository;
    @Mock
    private UserPetWalkMapper walkMapper;

    private UserPetWalkService service;
    private UserPet pet;

    @BeforeEach
    void setUp() {
        service = new UserPetWalkService(
                walkRepository, petRepository, walkMapper, new CanineWalkCalorieCalculator());
        pet = new UserPet();
        pet.setId(1);
        pet.setPetWeight(10);
    }

    @Test
    void returnsZeroSummaryWhenMonthHasNoWalks() {
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of());

        PetWalkSummaryResponseDTO result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getWalkCount()).isZero();
        assertThat(result.getTotalDistanceMeters()).isZero();
        assertThat(result.getTotalDurationSeconds()).isZero();
        assertThat(result.getAverageSpeedKmh()).isZero();
        assertThat(result.getEstimatedCaloriesKcal()).isZero();
        assertThat(result.getDailySummaries()).isEmpty();
    }

    @Test
    void summarizesSingleWalk() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 900);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(walk));

        PetWalkSummaryResponseDTO result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getWalkCount()).isEqualTo(1);
        assertThat(result.getTotalDistanceMeters()).isEqualTo(1_000);
        assertThat(result.getTotalDurationSeconds()).isEqualTo(900);
        assertThat(result.getAverageSpeedKmh()).isEqualTo(4.0);
        assertThat(result.getEstimatedCaloriesKcal()).isEqualTo(12);
        assertThat(result.getDailySummaries()).hasSize(1);
    }

    @Test
    void aggregatesMultipleWalksByDayAndSumsRoundedIndividualCalories() {
        UserPetWalk first = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        UserPetWalk second = walk(12, LocalDate.of(2026, 10, 2), 2_000, 6, 1_800);
        UserPetWalk third = walk(13, LocalDate.of(2026, 10, 3), 500, 5, 300);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(first, second, third));

        PetWalkSummaryResponseDTO result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getWalkCount()).isEqualTo(3);
        assertThat(result.getTotalDistanceMeters()).isEqualTo(3_500);
        assertThat(result.getTotalDurationSeconds()).isEqualTo(2_700);
        assertThat(result.getAverageSpeedKmh()).isEqualTo(5.1);
        assertThat(result.getEstimatedCaloriesKcal()).isEqualTo(42);
        assertThat(result.getDailySummaries()).hasSize(2);
        assertThat(result.getDailySummaries().getFirst().getWalkCount()).isEqualTo(2);
        assertThat(result.getDailySummaries().getFirst().getEstimatedCaloriesKcal()).isEqualTo(36);
    }

    @Test
    void ignoresInvalidDistanceAndDurationValues() {
        UserPetWalk invalid = walk(11, LocalDate.of(2026, 10, 2), -100, 4, -60);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(invalid));

        PetWalkSummaryResponseDTO result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getTotalDistanceMeters()).isZero();
        assertThat(result.getTotalDurationSeconds()).isZero();
        assertThat(result.getAverageSpeedKmh()).isZero();
        assertThat(result.getEstimatedCaloriesKcal()).isZero();
    }

    @Test
    void excludesZeroSpeedOnlyFromAverageSpeedCalculation() {
        UserPetWalk zeroSpeed = walk(11, LocalDate.of(2026, 10, 2), 1_000, 0, 600);
        UserPetWalk validSpeed = walk(12, LocalDate.of(2026, 10, 2), 1_000, 4, 900);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(zeroSpeed, validSpeed));

        PetWalkSummaryResponseDTO result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getWalkCount()).isEqualTo(2);
        assertThat(result.getTotalDistanceMeters()).isEqualTo(2_000);
        assertThat(result.getTotalDurationSeconds()).isEqualTo(1_500);
        assertThat(result.getAverageSpeedKmh()).isEqualTo(4.0);
        assertThat(result.getEstimatedCaloriesKcal()).isEqualTo(24);
    }

    @Test
    void returnsNullCaloriesWhenCurrentPetWeightIsMissing() {
        pet.setPetWeight(null);
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(walk));

        assertThat(service.getWalkSummary(1, 2026, 10).getEstimatedCaloriesKcal()).isNull();
    }

    @Test
    void capsCalorieSumInsteadOfOverflowingInteger() {
        pet.setPetWeight(Integer.MAX_VALUE);
        UserPetWalk first = walk(11, LocalDate.of(2026, 10, 2), Integer.MAX_VALUE, 4, 600);
        UserPetWalk second = walk(12, LocalDate.of(2026, 10, 2), Integer.MAX_VALUE, 4, 600);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(first, second));

        assertThat(service.getWalkSummary(1, 2026, 10).getEstimatedCaloriesKcal())
                .isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void addsEstimatedCaloriesToExistingWalkDetailResponse() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        when(walkRepository.findById(11)).thenReturn(Optional.of(walk));

        PetWalkResponseDTO result = service.getWalk(11);

        assertThat(result.getEstimatedCaloriesKcal()).isEqualTo(12);
        assertThat(result.getDistance()).isEqualTo(1_000);
        assertThat(result.getAverageSpeed()).isEqualTo(4);
    }

    @Test
    void queriesOnlyRequestedPetAndMonth() {
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30)))
                .thenReturn(List.of());

        service.getWalkSummary(1, 2026, 9);

        verify(walkRepository).findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30));
    }

    @Test
    void rejectsInvalidPeriod() {
        assertThatThrownBy(() -> service.getWalkSummary(1, 2026, 13))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getWalkSummary(1, 0, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getWalkSummary(1, 1_000_000_000, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void returnsNotFoundWhenPetDoesNotExist() {
        when(petRepository.findByIdAndDeletedAtIsNull(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getWalkSummary(99, 2026, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    private UserPetWalk walk(
            int id, LocalDate date, int distanceMeters, int averageSpeedKmh, long elapsedSeconds) {
        UserPetWalk walk = new UserPetWalk();
        walk.setId(id);
        walk.setPet(pet);
        walk.setWalkDate(date);
        walk.setDistance(distanceMeters);
        walk.setAverageSpeed(averageSpeedKmh);
        walk.setStartAt(LocalDateTime.of(date, java.time.LocalTime.of(10, 0)));
        walk.setEndAt(walk.getStartAt().plusSeconds(elapsedSeconds));
        return walk;
    }
}
