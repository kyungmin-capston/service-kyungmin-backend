package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.DatabaseDogBreedReference;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

/** 일별 산책 집계, 상세 응답, 예외 및 경계값에 관한 서비스 규칙을 검증한다. */
@ExtendWith(MockitoExtension.class)
class UserPetWalkServiceTest {

    @Mock
    private UserPetWalkRepository walkRepository;
    @Mock
    private UserPetRepository petRepository;
    @Mock
    private DatabaseDogBreedReference dogBreedReference;
    private final UserPetWalkMapper walkMapper = Mappers.getMapper(UserPetWalkMapper.class);

    private UserPetWalkService service;
    private UserPet pet;

    @BeforeEach
    void setUp() {
        service = new UserPetWalkService(walkRepository, petRepository, walkMapper, dogBreedReference);
        pet = new UserPet();
        pet.setId(1);
        pet.setPetWeight(10);
    }

    @Test
    @DisplayName("산책이 없는 달은 일별 통계를 빈 목록으로 반환한다")
    void returnsEmptyDailySummariesWhenMonthHasNoWalks() {
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of());

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("산책 한 건의 거리, 시간, 속도와 예상 칼로리를 집계한다")
    void summarizesSingleWalk() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 900);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(walk));

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getWalkDate()).isEqualTo(LocalDate.of(2026, 10, 2));
        assertThat(result.getFirst().getWalkCount()).isEqualTo(1);
        assertThat(result.getFirst().getTotalDistanceMeters()).isEqualTo(1_000);
        assertThat(result.getFirst().getTotalDurationSeconds()).isEqualTo(900);
        assertThat(result.getFirst().getAverageSpeedKmh()).isEqualTo(4.0);
        assertThat(result.getFirst().getEstimatedCaloriesKcal()).isEqualTo(12);
        assertThat(result.getFirst().getIntensityLevel()).isEqualTo("VERY_LOW");
    }

    @Test
    void 단일_산책_목록_응답에_레벨과_예상_칼로리를_포함한다() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 900);
        when(walkRepository.findByPetId(1)).thenReturn(List.of(walk));

        var result = service.getWalksByPetId(1);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getEstimatedCaloriesKcal()).isEqualTo(12);
        assertThat(result.getFirst().getLevel()).isEqualTo("GOOD");
    }

    @Test
    @DisplayName("여러 날짜의 산책을 일별로 묶고 개별 반올림 칼로리를 합산한다")
    void aggregatesMultipleWalksByDayAndSumsRoundedIndividualCalories() {
        // Given
        UserPetWalk first = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        UserPetWalk second = walk(12, LocalDate.of(2026, 10, 2), 2_000, 6, 1_800);
        UserPetWalk third = walk(13, LocalDate.of(2026, 10, 3), 500, 5, 300);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(first, second, third));

        // When
        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.getFirst().getWalkDate()).isEqualTo(LocalDate.of(2026, 10, 2));
        assertThat(result.getFirst().getWalkCount()).isEqualTo(2);
        assertThat(result.getFirst().getTotalDistanceMeters()).isEqualTo(3_000);
        assertThat(result.getFirst().getTotalDurationSeconds()).isEqualTo(2_400);
        assertThat(result.getFirst().getAverageSpeedKmh()).isEqualTo(5.1);
        assertThat(result.getFirst().getEstimatedCaloriesKcal()).isEqualTo(36);
        assertThat(result.getFirst().getIntensityLevel()).isEqualTo("LOW");
        assertThat(result.get(1).getWalkDate()).isEqualTo(LocalDate.of(2026, 10, 3));
        assertThat(result.get(1).getWalkCount()).isEqualTo(1);
        assertThat(result.get(1).getTotalDistanceMeters()).isEqualTo(500);
        assertThat(result.get(1).getTotalDurationSeconds()).isEqualTo(300);
        assertThat(result.get(1).getEstimatedCaloriesKcal()).isEqualTo(6);
    }

    @Test
    @DisplayName("음수 거리와 역전된 산책 시간은 집계에서 0으로 처리한다")
    void ignoresInvalidDistanceAndDurationValues() {
        UserPetWalk invalid = walk(11, LocalDate.of(2026, 10, 2), -100, 4, -60);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(invalid));

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getTotalDistanceMeters()).isZero();
        assertThat(result.getFirst().getTotalDurationSeconds()).isZero();
        assertThat(result.getFirst().getAverageSpeedKmh()).isZero();
        assertThat(result.getFirst().getEstimatedCaloriesKcal()).isZero();
    }

    @Test
    @DisplayName("속도가 0인 산책은 평균 속도 계산에서만 제외한다")
    void excludesZeroSpeedOnlyFromAverageSpeedCalculation() {
        UserPetWalk zeroSpeed = walk(11, LocalDate.of(2026, 10, 2), 1_000, 0, 600);
        UserPetWalk validSpeed = walk(12, LocalDate.of(2026, 10, 2), 1_000, 4, 900);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(zeroSpeed, validSpeed));

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getWalkCount()).isEqualTo(2);
        assertThat(result.getFirst().getTotalDistanceMeters()).isEqualTo(2_000);
        assertThat(result.getFirst().getTotalDurationSeconds()).isEqualTo(1_500);
        assertThat(result.getFirst().getAverageSpeedKmh()).isEqualTo(4.0);
        assertThat(result.getFirst().getEstimatedCaloriesKcal()).isEqualTo(24);
    }

    @Test
    @DisplayName("현재 반려동물 체중이 없으면 예상 칼로리를 null로 반환한다")
    void returnsNullCaloriesWhenCurrentPetWeightIsMissing() {
        pet.setPetWeight(null);
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(walk));

        assertThat(service.getWalkSummary(1, 2026, 10).getFirst().getEstimatedCaloriesKcal()).isNull();

        pet.setPetWeight(0);
        assertThat(service.getWalkSummary(1, 2026, 10).getFirst().getEstimatedCaloriesKcal()).isNull();
    }

    @Test
    @DisplayName("칼로리 합계가 정수 범위를 넘으면 Integer 최댓값으로 제한한다")
    void capsCalorieSumInsteadOfOverflowingInteger() {
        pet.setPetWeight(Integer.MAX_VALUE);
        UserPetWalk first = walk(11, LocalDate.of(2026, 10, 2), Integer.MAX_VALUE, 4, 600);
        UserPetWalk second = walk(12, LocalDate.of(2026, 10, 2), Integer.MAX_VALUE, 4, 600);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(first, second));

        assertThat(service.getWalkSummary(1, 2026, 10).getFirst().getEstimatedCaloriesKcal())
                .isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("기존 산책 상세 필드를 유지하면서 예상 칼로리를 추가한다")
    void addsEstimatedCaloriesToExistingWalkDetailResponse() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        when(walkRepository.findById(11)).thenReturn(Optional.of(walk));

        UserPetWalkDetailDTO result = service.getWalk(11);

        assertThat(result.getEstimatedCaloriesKcal()).isEqualTo(12);
        assertThat(result.getLevel()).isEqualTo("HIGH");
        assertThat(result.getDistance()).isEqualTo(1_000);
        assertThat(result.getAverageSpeed()).isEqualTo(4);
    }

    @Test
    @DisplayName("상세 조회에서 거리가 0 또는 음수이면 거리와 예상 칼로리를 모두 0으로 반환한다")
    void returnsZeroDistanceAndCaloriesForNonPositiveDetailDistance() {
        UserPetWalk zeroDistance = walk(11, LocalDate.of(2026, 10, 2), 0, 0, 600);
        UserPetWalk negativeDistance = walk(12, LocalDate.of(2026, 10, 2), -100, 0, 600);
        when(walkRepository.findById(11)).thenReturn(Optional.of(zeroDistance));
        when(walkRepository.findById(12)).thenReturn(Optional.of(negativeDistance));

        UserPetWalkDetailDTO zeroResult = service.getWalk(11);
        UserPetWalkDetailDTO negativeResult = service.getWalk(12);

        assertThat(zeroResult.getDistance()).isZero();
        assertThat(zeroResult.getEstimatedCaloriesKcal()).isZero();
        assertThat(negativeResult.getDistance()).isZero();
        assertThat(negativeResult.getEstimatedCaloriesKcal()).isZero();
    }

    @Test
    @DisplayName("상세 조회에서 체중이 없거나 0이면 거리에 관계없이 예상 칼로리는 null이다")
    void returnsNullDetailCaloriesForMissingOrInvalidWeight() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 1_000, 4, 600);
        when(walkRepository.findById(11)).thenReturn(Optional.of(walk));

        pet.setPetWeight(null);
        assertThat(service.getWalk(11).getEstimatedCaloriesKcal()).isNull();
        pet.setPetWeight(0);
        assertThat(service.getWalk(11).getEstimatedCaloriesKcal()).isNull();
        walk.setDistance(0);
        assertThat(service.getWalk(11).getEstimatedCaloriesKcal()).isNull();
    }

    @Test
    @DisplayName("상세 조회에서 예상 칼로리가 정수 범위를 넘으면 Integer 최댓값으로 제한한다")
    void capsDetailCaloriesInsteadOfOverflowingInteger() {
        pet.setPetWeight(Integer.MAX_VALUE);
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), Integer.MAX_VALUE, 4, 600);
        when(walkRepository.findById(11)).thenReturn(Optional.of(walk));

        assertThat(service.getWalk(11).getEstimatedCaloriesKcal()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("요청한 반려동물과 월의 시작일부터 마지막 날까지만 조회한다")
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
    @DisplayName("올해를 포함한 최근 10년 중 가장 오래된 연도는 조회할 수 있다")
    void acceptsOldestYearInSummaryRange() {
        int oldestYear = Year.now(ZoneId.of("Asia/Seoul")).getValue() - 9;
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(oldestYear, 1, 1), LocalDate.of(oldestYear, 1, 31)))
                .thenReturn(List.of());

        assertThat(service.getWalkSummary(1, oldestYear, 1)).isEmpty();
    }

    @Test
    @DisplayName("유효 범위를 벗어난 연도와 월은 HTTP 400 예외를 발생시킨다")
    void rejectsInvalidPeriod() {
        // When / Then
        assertThatThrownBy(() -> service.getWalkSummary(1, 2026, 13))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        int currentYear = Year.now(ZoneId.of("Asia/Seoul")).getValue();
        assertThatThrownBy(() -> service.getWalkSummary(1, currentYear - 10, 12))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getWalkSummary(1, currentYear + 1, 1))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    @DisplayName("반려동물이 존재하지 않으면 HTTP 404 예외를 발생시킨다")
    void returnsNotFoundWhenPetDoesNotExist() {
        when(petRepository.findByIdAndDeletedAtIsNull(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getWalkSummary(99, 2026, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void 종료_시각이_시작_시각보다_늦지_않으면_산책을_저장하지_않는다() {
        UserPetWalkCreateDTO request = request(1800, 3,
                LocalDateTime.of(2026, 10, 28, 10, 0),
                LocalDateTime.of(2026, 10, 28, 10, 0));

        assertThatThrownBy(() -> service.createWalk(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Walk endAt must be after startAt");

        verifyNoInteractions(walkRepository, petRepository);
    }

    @Test
    void 음수_거리나_평균속도는_산책을_저장하지_않는다() {
        UserPetWalkCreateDTO request = request(-1, 3,
                LocalDateTime.of(2026, 10, 28, 10, 0),
                LocalDateTime.of(2026, 10, 28, 10, 30));

        assertThatThrownBy(() -> service.createWalk(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Walk distance and average speed must not be negative");

        verifyNoInteractions(walkRepository, petRepository);
    }

    @Test
    @DisplayName("하루 거리와 활동 시간을 합산해 일일 강도를 다시 산출한다")
    void recalculatesIntensityFromDailyTotals() {
        UserPetWalk first = walk(11, LocalDate.of(2026, 10, 2), 3_000, 4, 1_800);
        UserPetWalk second = walk(12, LocalDate.of(2026, 10, 2), 3_000, 4, 1_800);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(first, second));

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getWalkCount()).isEqualTo(2);
        assertThat(result.getFirst().getTotalDistanceMeters()).isEqualTo(6_000);
        assertThat(result.getFirst().getIntensityLevel()).isEqualTo("GOOD");
    }

    @Test
    @DisplayName("견종 체격과 노령 기준에 따라 같은 하루 산책을 다르게 분류한다")
    void adjustsDailyIntensityForBreedSizeAndAge() {
        UserPetWalk walk = walk(11, LocalDate.of(2026, 10, 2), 4_000, 4, 3_600);
        pet.setPetBreed("테스트 견종");
        pet.setPetBirth(LocalDate.now(ZoneId.of("Asia/Seoul")).minusYears(10).minusMonths(2));
        DatabaseDogBreedReference.Assessment seniorSmallBreed =
                new DatabaseDogBreedReference.Assessment(
                        "테스트 견종", "TOY_SMALL", 10, "SENIOR", 5,
                        "NOT_ABOVE_REFERENCE_MAX", "TYPICAL");
        when(dogBreedReference.assess("테스트 견종", 10, 10)).thenReturn(seniorSmallBreed);
        when(petRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(pet));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(walk));

        List<PetWalkDailySummaryDTO> result = service.getWalkSummary(1, 2026, 10);

        assertThat(result.getFirst().getIntensityLevel()).isEqualTo("HIGH");
    }

    private UserPetWalkCreateDTO request(int distance, int averageSpeed, LocalDateTime startAt,
            LocalDateTime endAt) {
        return new UserPetWalkCreateDTO(7, distance, averageSpeed, startAt, endAt, null);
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
