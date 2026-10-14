package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import org.springframework.stereotype.Component;

/**
 * 반려견의 체중과 이동 거리로 산책 중 이동 에너지를 추정한다.
 *
 * <p>공식은 육상 포유류의 이동 비용 회귀식을 kcal/km 단위로 환산한
 * {@code 2.557 * weightKg^0.68 * distanceKm}이다. 반려견의 품종, 보행,
 * 경사, 휴식 및 냄새 맡기 등을 반영하지 못하므로 실제 총 소비 칼로리가 아닌
 * 예상값이다. 반려견 이외 동물에 대한 계산기로 사용하지 않는다.</p>
 */
@Component
public class CanineWalkCalorieCalculator {

    private static final double TRANSPORT_COST_FACTOR = 2.557;
    private static final double BODY_WEIGHT_EXPONENT = 0.68;
    private static final double METERS_PER_KILOMETER = 1_000.0;

    /**
     * 반려견의 현재 체중과 이동 거리로 이동 에너지를 정수 kcal 단위로 추정한다.
     *
     * @param weightKg 현재 반려견 체중(kg)
     * @param distanceMeters 이동 거리(m)
     * @return 반올림한 예상 kcal, 체중이 없거나 유효하지 않으면 {@code null}
     */
    public Integer estimateCalories(Integer weightKg, long distanceMeters) {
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
}
