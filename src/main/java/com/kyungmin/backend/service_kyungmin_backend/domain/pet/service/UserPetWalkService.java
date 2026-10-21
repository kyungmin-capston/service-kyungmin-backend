package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSavePointRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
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
 * <p>거리와 시간의 비정상 값을 집계에서 보정하고, 저장된 평균 속도와 현재
 * 반려견 체중을 이용해 통계 및 예상 소모 칼로리를 계산한다.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserPetWalkService {

    private static final double TRANSPORT_COST_FACTOR = 2.557;
    private static final double BODY_WEIGHT_EXPONENT = 0.68;
    private static final double METERS_PER_KILOMETER = 1_000.0;

    private final UserPetWalkRepository userPetWalkRepository;
    private final UserPetRepository userPetRepository;
    private final UserPetWalkMapper userPetWalkMapper;

    /**
     * 산책 기록을 생성한다. 산책 날짜가 없으면 시작 시각의 날짜를 사용한다.
     *
     * @param dto 산책 생성 요청
     * @return 생성된 산책 기록
     */
    public UserPetWalkDTO createWalk(UserPetWalkCreateDTO dto) {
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
        return userPetWalkMapper.toResponse(walk);
    }

    /**
     * 지정한 산책에 GPS 경로 포인트를 추가한다.
     *
     * @param walkId 산책 기록 식별자
     * @param dto 저장할 위치 정보
     * @return 저장된 경로 포인트
     */
    public PetWalkPointDTO savePoint(Integer walkId, PetWalkSavePointRequestDTO dto) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        PetWalkPoint point = new PetWalkPoint();
        point.setLatitude(dto.getLatitude());
        point.setLongitude(dto.getLongitude());
        point.setAccuracy(dto.getAccuracy());
        walk.addPoint(point);

        userPetWalkRepository.save(walk);
        return toPointDto(point);
    }

    /**
     * 산책 기록과 저장된 GPS 포인트, 현재 체중 기준 예상 칼로리를 조회한다.
     *
     * @param walkId 산책 기록 식별자
     * @return 산책 상세 응답
     */
    @Transactional(readOnly = true)
    public PetWalkResponseDTO getWalk(Integer walkId) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        return toWalkResponse(walk);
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
                .map(userPetWalkMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * 특정 반려견의 해당 월 날짜별 통계를 계산한다.
     *
     * @param petId 반려견 식별자
     * @param year 조회 연도(1~999,999,999)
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

        return summarizeWalksByDay(pet, walks);
    }

    /** 조회한 산책을 날짜별로 묶어 일별 통계만 구성한다. */
    private List<PetWalkDailySummaryDTO> summarizeWalksByDay(UserPet pet, List<UserPetWalk> walks) {
        return walks.stream()
                .collect(Collectors.groupingBy(
                        UserPetWalk::getWalkDate,
                        LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toDailySummary(pet.getPetWeight(), entry.getKey(), entry.getValue()))
                .toList();
    }

    /** 같은 날짜의 산책들을 하나의 일별 통계로 합산한다. */
    private PetWalkDailySummaryDTO toDailySummary(
            Integer weightKg, LocalDate walkDate, List<UserPetWalk> walks) {
        return new PetWalkDailySummaryDTO(
                walkDate,
                walks.size(),
                walks.stream().mapToLong(this::validDistanceMeters).sum(),
                walks.stream().mapToLong(this::elapsedDurationSeconds).sum(),
                calculateAggregateAverageSpeed(walks),
                sumEstimatedCalories(weightKg, walks));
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
                .mapToLong(walk -> estimateCalories(
                        weightKg, validDistanceMeters(walk)))
                .sum();
        return (int) Math.min(Integer.MAX_VALUE, totalCalories);
    }

    /**
     * 반려견의 현재 체중과 이동 거리로 이동 에너지를 정수 kcal 단위로 추정한다.
     * 육상 포유류 이동 비용 회귀식을 kcal/km로 환산한
     * {@code 2.557 * weightKg^0.68 * distanceKm}을 사용한다. 품종, 보행,
     * 경사, 휴식 및 냄새 맡기 등을 반영하지 못하므로 실제 총 소비 칼로리가 아닌
     * 예상값이며, 반려견 이외 동물에는 적용하지 않는다.
     *
     * @param weightKg 현재 반려견 체중(kg)
     * @param distanceMeters 이동 거리(m)
     * @return 반올림한 예상 kcal, 체중이 없거나 유효하지 않으면 {@code null}
     */
    private Integer estimateCalories(Integer weightKg, long distanceMeters) {
        if (weightKg == null || weightKg <= 0) {
            return null;
        }
        if (distanceMeters <= 0) {
            return 0;
        }

        double distanceKm = distanceMeters / METERS_PER_KILOMETER;
        double estimate = TRANSPORT_COST_FACTOR
                * Math.pow(weightKg, BODY_WEIGHT_EXPONENT)
                * distanceKm;
        return (int) Math.min(Integer.MAX_VALUE, Math.round(estimate));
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
            double walkDistanceKm = distanceMeters / 1_000.0;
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

    private PetWalkResponseDTO toWalkResponse(UserPetWalk walk) {
        PetWalkResponseDTO response = new PetWalkResponseDTO();
        response.setWalkId(walk.getId());
        response.setPetId(walk.getPet().getId());
        response.setDistance(walk.getDistance());
        response.setAverageSpeed(walk.getAverageSpeed());
        response.setStartAt(walk.getStartAt());
        response.setEndAt(walk.getEndAt());
        response.setWalkDate(walk.getWalkDate());
        response.setEstimatedCaloriesKcal(estimateCalories(
                walk.getPet().getPetWeight(), validDistanceMeters(walk)));
        response.setPoints(walk.getPoints().stream().map(this::toPointDto).collect(Collectors.toList()));
        return response;
    }

    /** 조회 기간의 비즈니스 범위를 검증하고 월 단위 값으로 변환한다. */
    private YearMonth toTargetMonth(int year, int month) {
        if (year < 1 || year > 999_999_999 || month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.");
        }
        try {
            return YearMonth.of(year, month);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.", exception);
        }
    }

    private PetWalkPointDTO toPointDto(PetWalkPoint point) {
        return new PetWalkPointDTO(point.getId(), point.getLatitude(), point.getLongitude(), point.getAccuracy());
    }
}
