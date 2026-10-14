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
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSummaryResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.PetWalkPoint;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserPetWalkService {

    private final UserPetWalkRepository userPetWalkRepository;
    private final UserPetRepository userPetRepository;
    private final UserPetWalkMapper userPetWalkMapper;
    private final CanineWalkCalorieCalculator calorieCalculator;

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

    @Transactional(readOnly = true)
    public PetWalkResponseDTO getWalk(Integer walkId) {
        UserPetWalk walk = userPetWalkRepository.findById(walkId)
                .orElseThrow(() -> new IllegalArgumentException("UserPetWalk not found"));

        return toWalkResponse(walk);
    }

    @Transactional(readOnly = true)
    public List<UserPetWalkDTO> getWalksByPetId(Integer petId) {
        return userPetWalkRepository.findByPetId(petId).stream()
                .map(userPetWalkMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PetWalkSummaryResponseDTO getWalkSummary(Integer petId, int year, int month) {
        YearMonth targetMonth;
        try {
            targetMonth = YearMonth.of(year, month);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.", exception);
        }

        UserPet pet = userPetRepository.findByIdAndDeletedAtIsNull(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        List<UserPetWalk> walks = userPetWalkRepository
                .findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
                        petId, targetMonth.atDay(1), targetMonth.atEndOfMonth());

        return summarizeWalks(pet, targetMonth, walks);
    }

    private PetWalkSummaryResponseDTO summarizeWalks(
            UserPet pet, YearMonth targetMonth, List<UserPetWalk> walks) {
        List<PetWalkDailySummaryDTO> dailySummaries = walks.stream()
                .collect(Collectors.groupingBy(
                        UserPetWalk::getWalkDate,
                        LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toDailySummary(pet.getPetWeight(), entry.getKey(), entry.getValue()))
                .toList();

        long totalDistanceMeters = walks.stream().mapToLong(this::validDistanceMeters).sum();
        long totalDurationSeconds = walks.stream().mapToLong(this::elapsedDurationSeconds).sum();
        Integer estimatedCaloriesKcal = sumEstimatedCalories(pet.getPetWeight(), walks);

        return new PetWalkSummaryResponseDTO(
                pet.getId(),
                targetMonth.getYear(),
                targetMonth.getMonthValue(),
                walks.size(),
                totalDistanceMeters,
                totalDurationSeconds,
                calculateAggregateAverageSpeed(walks),
                estimatedCaloriesKcal,
                dailySummaries);
    }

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

    private Integer sumEstimatedCalories(Integer weightKg, List<UserPetWalk> walks) {
        if (walks.isEmpty()) {
            return 0;
        }
        if (weightKg == null || weightKg <= 0) {
            return null;
        }
        long totalCalories = walks.stream()
                .mapToLong(walk -> calorieCalculator.estimateCalories(
                        weightKg, validDistanceMeters(walk)))
                .sum();
        return (int) Math.min(Integer.MAX_VALUE, totalCalories);
    }

    /**
     * 기존 프론트가 일시정지를 제외한 추적 시간으로 저장한 개별 평균 속도를 이용한다.
     * 각 기록의 거리/저장 속도로 활동 시간을 역산한 뒤 전체 거리/전체 활동 시간으로
     * 월·일 평균을 계산한다. endAt-startAt은 일시정지를 포함하므로 속도 계산에는 쓰지 않는다.
     * 저장 속도가 정수로 반올림되어 있으므로 집계 속도도 근사값이며, 0 이하 속도는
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

    private long validDistanceMeters(UserPetWalk walk) {
        return walk.getDistance() == null ? 0 : Math.max(0, walk.getDistance().longValue());
    }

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
        response.setEstimatedCaloriesKcal(calorieCalculator.estimateCalories(
                walk.getPet().getPetWeight(), validDistanceMeters(walk)));
        response.setPoints(walk.getPoints().stream().map(this::toPointDto).collect(Collectors.toList()));
        return response;
    }

    private PetWalkPointDTO toPointDto(PetWalkPoint point) {
        return new PetWalkPointDTO(point.getId(), point.getLatitude(), point.getLongitude(), point.getAccuracy());
    }
}
