package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.DatabaseDogBreedReference;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.WalkMetricsCalculator;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.PetWalkPoint;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

import lombok.RequiredArgsConstructor;

/**
 * 반려견 산책 기록의 생성, 경로 포인트 저장, 상세·목록 조회와 일별 집계를 담당한다.
 *
 * 거리와 시간의 비정상 값을 집계에서 보정하고, 저장된 평균 속도와 현재
 * 반려견 체중을 이용해 통계 및 예상 소모 칼로리를 계산한다.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserPetWalkService {

    private static final double METERS_PER_KILOMETER = 1_000.0;
    private static final double DAILY_REFERENCE_DURATION_MINUTES = 90.0;
    private static final double DAILY_REFERENCE_SPEED_KMH = 6.5;
    private static final double UNKNOWN_BREED_DAILY_DISTANCE_METERS = 6_000.0;
    private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
    private static final int SUMMARY_YEAR_RANGE = 10;

    private final UserPetWalkRepository userPetWalkRepository;
    private final UserPetRepository userPetRepository;
    private final UserPetWalkMapper userPetWalkMapper;
    private final DatabaseDogBreedReference dogBreedReference;

    /**
     * 산책 기록을 생성한다. 산책 날짜가 없으면 시작 시각의 날짜를 사용한다.
     *
     * @param dto 산책 생성 요청
     * @return 생성된 산책 기록
     */
    public UserPetWalkDTO createWalk(UserPetWalkCreateDTO dto) {
        if (dto == null || dto.getPetId() == null || dto.getDistance() == null
                || dto.getAverageSpeed() == null || dto.getStartAt() == null || dto.getEndAt() == null) {
            throw new IllegalArgumentException("Required walk fields must not be null");
        }
        if (dto.getDistance() < 0 || dto.getAverageSpeed() < 0) {
            throw new IllegalArgumentException("Walk distance and average speed must not be negative");
        }
        if (!dto.getEndAt().isAfter(dto.getStartAt())) {
            throw new IllegalArgumentException("Walk endAt must be after startAt");
        }

        UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(dto.getPetId())
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        UserPetWalk walk = new UserPetWalk();
        walk.setPet(pet);
        walk.setDistance(dto.getDistance());
        walk.setAverageSpeed(dto.getAverageSpeed());
        walk.setStartAt(dto.getStartAt());
        walk.setEndAt(dto.getEndAt());
        walk.setWalkDate(dto.getWalkDate() != null ? dto.getWalkDate() : dto.getStartAt().toLocalDate());

        userPetWalkRepository.save(walk);
        return toWalkResponse(walk);
    }

    /**
     * 지정한 산책에 GPS 경로 포인트를 추가한다.
     *
     * @param walkId 산책 기록 식별자
     * @param dto 저장할 위치 정보
     * @return 저장된 경로 포인트
     */
    public PetWalkPointDTO savePoint(Integer walkId, PetWalkPointCreateDTO dto) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        PetWalkPoint point = new PetWalkPoint();
        point.setLatitude(dto.getLatitude());
        point.setLongitude(dto.getLongitude());
        point.setAccuracy(dto.getAccuracy());
        walk.addPoint(point);

        userPetWalkRepository.save(walk);
        return userPetWalkMapper.toPointResponse(point);
    }

    /**
     * 산책 기록과 저장된 GPS 포인트, 현재 체중 기준 예상 칼로리를 조회한다.
     *
     * @param walkId 산책 기록 식별자
     * @return 산책 상세 응답
     */
    @Transactional(readOnly = true)
    public UserPetWalkDetailDTO getWalk(Integer walkId) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        return toWalkDetailDto(walk);
    }

    /**
     * 특정 반려견의 전체 산책 기록을 조회한다.
     *
     * @param petId 반려견 식별자
     * @return 산책 기록 목록
     */
    @Transactional(readOnly = true)
    public List<UserPetWalkDTO> getWalksByPetId(Integer petId) {
        return userPetWalkRepository.findByPetId(petId).stream()
                .map(this::toWalkResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserPetWalkDTO> getWalksByPetIdAndDate(Integer petId, LocalDateTime date) {
        if (date == null) {
            throw new IllegalArgumentException("date is required");
        }
        return userPetWalkRepository.findByPetIdAndWalkDateOrderByStartAtAsc(petId, date.toLocalDate()).stream()
                .map(this::toWalkResponse)
                .collect(Collectors.toList());
    }

    private UserPetWalkDTO toWalkResponse(UserPetWalk walk) {
        UserPetWalkDTO dto = userPetWalkMapper.toResponse(walk);
        UserPet pet = walk.getPet();
        long distanceMeters = validDistanceMeters(walk);

        dto.setEstimatedCaloriesKcal(WalkMetricsCalculator.estimatedCaloriesKcal(
                pet.getPetWeight(), distanceMeters));
        dto.setLevel(walkIntensityLevel(walk, distanceMeters));
        return dto;
    }

    private String walkIntensityLevel(UserPetWalk walk, long distanceMeters) {
        UserPet pet = walk.getPet();
        Integer ageYears = ageYearsAt(pet.getPetBirth(), walk.getWalkDate());
        DatabaseDogBreedReference.Assessment breedAssessment = dogBreedReference.assess(
                pet.getPetBreed(), pet.getPetWeight(), ageYears);
        long durationSeconds = elapsedDurationSeconds(walk);
        double speedKmh = durationSeconds <= 0
                ? 0
                : distanceMeters / METERS_PER_KILOMETER / (durationSeconds / 3_600.0);
        return WalkMetricsCalculator.intensityLevel(
                (int) Math.min(Integer.MAX_VALUE, distanceMeters), durationSeconds / 60.0,
                speedKmh, breedAssessment, ageYears);
    }

    /**
     * 특정 반려견의 해당 월 날짜별 통계를 계산한다.
     *
     * @param petId 반려견 식별자
     * @param year 조회 연도(올해-9 ~ 올해, 한국 시간 기준)
     * @param month 조회 월(1~12)
     * @return 산책한 날짜의 일별 통계 목록(기록이 없으면 빈 목록)
     */
    @Transactional(readOnly = true)
    public List<PetWalkDailySummaryDTO> getWalkSummary(Integer petId, int year, int month) {
        YearMonth targetMonth = toTargetMonth(year, month);

        UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        List<UserPetWalk> walks = userPetWalkRepository
                .findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                        petId, targetMonth.atDay(1), targetMonth.atEndOfMonth());

        LocalDate today = LocalDate.now(SERVICE_ZONE);
        Integer currentAgeYears = ageYearsAt(pet.getPetBirth(), today);
        DatabaseDogBreedReference.Assessment breedAssessment = walks.isEmpty()
                ? null
                : dogBreedReference.assess(pet.getPetBreed(), pet.getPetWeight(), currentAgeYears);
        return summarizeWalksByDay(pet, breedAssessment, walks);
    }

    /**
     * 하루 통합 리포트에서 사용할 해당 날짜의 거리·칼로리·강도 집계를 반환한다.
     */
    @Transactional(readOnly = true)
    public PetWalkDailySummaryDTO getDailyWalkSummary(Integer petId, LocalDate walkDate) {
        if (petId == null || walkDate == null) {
            throw new IllegalArgumentException("petId and walkDate are required");
        }

        UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        List<UserPetWalk> walks = userPetWalkRepository
                .findByPetIdAndWalkDateOrderByStartAtAsc(petId, walkDate);
        Integer ageYears = ageYearsAt(pet.getPetBirth(), walkDate);
        DatabaseDogBreedReference.Assessment breedAssessment = walks.isEmpty()
                ? null
                : dogBreedReference.assess(pet.getPetBreed(), pet.getPetWeight(), ageYears);
        return toDailySummary(pet.getPetWeight(), pet.getPetBirth(), breedAssessment, walkDate, walks);
    }

    /** 조회 기간이 올해를 포함한 최근 10년 이내인지 검증하고 월 단위 값으로 변환한다. */
    private YearMonth toTargetMonth(int year, int month) {
        int currentYear = Year.now(SERVICE_ZONE).getValue();
        int oldestYear = currentYear - SUMMARY_YEAR_RANGE + 1;
        if (year < oldestYear || year > currentYear || month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.");
        }
        try {
            return YearMonth.of(year, month);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.", exception);
        }
    }

    /** 조회한 산책을 날짜별로 묶어 일별 통계만 구성한다. */
    private List<PetWalkDailySummaryDTO> summarizeWalksByDay(
            UserPet pet, DatabaseDogBreedReference.Assessment breedAssessment, List<UserPetWalk> walks) {
        return walks.stream()
                .collect(Collectors.groupingBy(
                        UserPetWalk::getWalkDate,
                        LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toDailySummary(
                        pet.getPetWeight(), pet.getPetBirth(), breedAssessment,
                        entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    /** 같은 날짜의 산책들을 하나의 일별 통계로 합산한다. */
    private PetWalkDailySummaryDTO toDailySummary(
            Integer weightKg, LocalDate birthDate, DatabaseDogBreedReference.Assessment breedAssessment,
            LocalDate walkDate, List<UserPetWalk> walks) {
        PetWalkDailySummaryDTO dto = new PetWalkDailySummaryDTO();
        dto.setWalkDate(walkDate);
        dto.setWalkCount((long) walks.size());
        long totalDistanceMeters = walks.stream().mapToLong(this::validDistanceMeters).sum();
        long totalDurationSeconds = walks.stream().mapToLong(this::elapsedDurationSeconds).sum();
        long activeDurationSeconds = calculateAggregateActiveDurationSeconds(walks);
        double averageSpeedKmh = calculateAggregateAverageSpeed(walks);
        dto.setTotalDistanceMeters(totalDistanceMeters);
        dto.setTotalDurationSeconds(totalDurationSeconds);
        dto.setAverageSpeedKmh(averageSpeedKmh);
        dto.setEstimatedCaloriesKcal(sumEstimatedCalories(weightKg, walks));
        dto.setIntensityLevel(dailyIntensityLevel(
                totalDistanceMeters, activeDurationSeconds, averageSpeedKmh, breedAssessment,
                ageYearsAt(birthDate, walkDate)));
        return dto;
    }

    private Integer ageYearsAt(LocalDate birthDate, LocalDate referenceDate) {
        return birthDate == null || birthDate.isAfter(referenceDate)
                ? null
                : Period.between(birthDate, referenceDate).getYears();
    }

    /**
     * 하루 합산 시간·거리와 가중 평균 속도 중 가장 높은 부담 비율로 일일 강도를 분류한다.
     * 일일 전용 기준을 사용하며 견종 활동 특성은 기준을, 노령 여부는 부담 보정을 반영한다.
     */
    private String dailyIntensityLevel(long distanceMeters, long durationSeconds, double speedKmh,
            DatabaseDogBreedReference.Assessment breedAssessment, Integer ageYears) {
        double adjustment = 1.0;
        if (breedAssessment != null && "HIGHER".equals(breedAssessment.activityNeed())) {
            adjustment *= 1.25;
        }
        boolean senior = breedAssessment != null
                ? ageYears != null && ageYears >= breedAssessment.seniorAgeThresholdYears()
                : ageYears != null && ageYears >= 10;
        if (senior) {
            adjustment *= 0.75;
        }

        double durationRatio = durationSeconds / 60.0 / (DAILY_REFERENCE_DURATION_MINUTES * adjustment);
        double distanceRatio = distanceMeters / (dailyReferenceDistanceMeters(breedAssessment) * adjustment);
        double baseRatio = Math.max(durationRatio, distanceRatio);
        double paceFactor = Math.max(0.75, Math.min(1.5, speedKmh / DAILY_REFERENCE_SPEED_KMH));
        double effortRatio = baseRatio * paceFactor;

        if (effortRatio < 0.25) {
            return "VERY_LOW";
        }
        if (effortRatio < 0.5) {
            return "LOW";
        }
        if (effortRatio < 1.0) {
            return "GOOD";
        }
        if (effortRatio < 1.75) {
            return "HIGH";
        }
        return "VERY_HIGH";
    }

    private double dailyReferenceDistanceMeters(DatabaseDogBreedReference.Assessment breedAssessment) {
        if (breedAssessment == null) {
            return UNKNOWN_BREED_DAILY_DISTANCE_METERS;
        }
        return switch (breedAssessment.sizeGroup()) {
            case "TOY_SMALL" -> 3_000.0;
            case "SMALL" -> 5_000.0;
            case "MEDIUM" -> 8_000.0;
            case "LARGE" -> 10_000.0;
            default -> UNKNOWN_BREED_DAILY_DISTANCE_METERS;
        };
    }

    /**
     * 저장된 정수 평균 속도로 일시정지를 제외한 활동 시간을 근사한다.
     * 속도가 없거나 유효하지 않은 기록은 시간 합산에서 제외한다.
     */
    private long calculateAggregateActiveDurationSeconds(List<UserPetWalk> walks) {
        double activeHours = 0;
        for (UserPetWalk walk : walks) {
            long distanceMeters = validDistanceMeters(walk);
            Integer averageSpeed = walk.getAverageSpeed();
            if (distanceMeters <= 0 || averageSpeed == null || averageSpeed <= 0) {
                continue;
            }
            activeHours += (distanceMeters / METERS_PER_KILOMETER) / averageSpeed;
        }
        return Math.round(activeHours * 3_600);
    }

    /**
     * 상세 응답과 일별 합계가 일치하도록 각 산책을 먼저 정수 kcal로 계산해 합산한다.
     * 빈 목록은 0, 산책은 있지만 현재 체중이 없거나 유효하지 않으면 null을 반환한다.
     */
    private Integer sumEstimatedCalories(Integer weightKg, List<UserPetWalk> walks) {
        if (walks.isEmpty()) {
            return 0;
        }
        if (weightKg == null || weightKg <= 0) {
            return null;
        }
        long totalCalories = walks.stream()
                .mapToLong(walk -> calculateCalories(
                        weightKg, validDistanceMeters(walk)))
                .sum();
        return (int) Math.min(Integer.MAX_VALUE, totalCalories);
    }

    /**
     * 체중이 유효한 경우에만 예상 칼로리를 계산한다.
     *
     * @param weightKg 현재 반려견 체중(kg)
     * @param distanceMeters 이동 거리(m)
     * @return 반올림한 예상 kcal, 체중이 없거나 유효하지 않으면 {@code null}
     */
    private Integer estimateCalories(Integer weightKg, long distanceMeters) {
        if (weightKg == null || weightKg <= 0) {
            return null;
        }
        return calculateCalories(weightKg, distanceMeters);
    }

    /**
     * 반려견의 현재 체중과 이동 거리로 이동 에너지를 정수 kcal 단위로 추정한다.
     * 육상 포유류 이동 비용 회귀식을 kcal/km로 환산한
     * {@code 2.557 * weightKg^0.68 * distanceKm}을 사용한다. 품종, 보행,
     * 경사, 휴식 및 냄새 맡기 등을 반영하지 못하므로 실제 총 소비 칼로리가 아닌
     * 예상값이며, 반려견 이외 동물에는 적용하지 않는다.
     * 체중 검증은 호출하는 쪽에서 끝낸 뒤 호출한다.
     *
     * @param weightKg 현재 반려견 체중(kg, 0보다 큼)
     * @param distanceMeters 이동 거리(m)
     * @return 반올림한 예상 kcal
     */
    private int calculateCalories(int weightKg, long distanceMeters) {
        return WalkMetricsCalculator.estimatedCaloriesKcal(weightKg, distanceMeters);
    }

    /**
     * 기존 프론트가 일시정지를 제외한 추적 시간으로 저장한 개별 평균 속도를 이용한다.
     * 각 기록의 거리/저장 속도로 활동 시간을 역산한 뒤 전체 거리/전체 활동 시간으로
     * 일별 평균을 계산한다. endAt-startAt은 일시정지를 포함하므로 속도 계산에는 쓰지 않는다.
     * 저장 속도가 정수로 반올림되어 있으므로 일별 속도도 근사값이며, 0 이하 속도는
     * 활동 시간을 역산할 수 없어 평균에서 제외한다.
     */
    private double calculateAggregateAverageSpeed(List<UserPetWalk> walks) {
        double distanceKm = 0;
        double inferredActiveHours = 0;

        for (UserPetWalk walk : walks) {
            long distanceMeters = validDistanceMeters(walk);
            Integer averageSpeed = walk.getAverageSpeed();
            if (distanceMeters <= 0 || averageSpeed == null || averageSpeed <= 0) {
                continue;
            }
            double walkDistanceKm = distanceMeters / METERS_PER_KILOMETER;
            distanceKm += walkDistanceKm;
            inferredActiveHours += walkDistanceKm / averageSpeed;
        }

        if (inferredActiveHours <= 0) {
            return 0;
        }
        return BigDecimal.valueOf(distanceKm / inferredActiveHours)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /** 저장된 거리가 없거나 음수인 기록은 집계 시 0m로 취급한다. */
    private long validDistanceMeters(UserPetWalk walk) {
        return walk.getDistance() == null ? 0 : Math.max(0, walk.getDistance().longValue());
    }

    /**
     * 시작·종료 시각의 경과 초를 계산한다. 현재 데이터 모델에는 일시정지 시간이
     * 별도로 없으므로 일시정지 구간도 포함하며, 누락되거나 역전된 시각은 0초로 처리한다.
     */
    private long elapsedDurationSeconds(UserPetWalk walk) {
        if (walk.getStartAt() == null || walk.getEndAt() == null) {
            return 0;
        }
        return Math.max(0, Duration.between(walk.getStartAt(), walk.getEndAt()).getSeconds());
    }

    /** 응답 거리와 예상 칼로리가 같은 기준이 되도록 보정된 거리를 함께 사용한다. */
    private UserPetWalkDetailDTO toWalkDetailDto(UserPetWalk walk) {
        long distanceMeters = validDistanceMeters(walk);
        UserPetWalkDetailDTO dto = userPetWalkMapper.toDetailResponse(walk);
        dto.setDistance((int) distanceMeters);
        dto.setLevel(walkIntensityLevel(walk, distanceMeters));
        dto.setEstimatedCaloriesKcal(estimateCalories(walk.getPet().getPetWeight(), distanceMeters));
        return dto;
    }
}
