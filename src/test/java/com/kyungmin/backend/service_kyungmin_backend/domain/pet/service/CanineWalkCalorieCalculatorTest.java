package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 반려견의 체중과 이동 거리 기반 예상 칼로리 계산 및 경계값 처리를 검증한다. */
class CanineWalkCalorieCalculatorTest {

    private final CanineWalkCalorieCalculator calculator = new CanineWalkCalorieCalculator();

    @Test
    @DisplayName("10kg 반려견이 1km 이동하면 예상 칼로리를 12kcal로 반올림한다")
    void estimatesCanineTransportEnergyFromWeightAndDistance() {
        assertThat(calculator.estimateCalories(10, 1_000)).isEqualTo(12);
    }

    @Test
    @DisplayName("이동 거리가 0 이하이면 예상 칼로리를 0으로 반환한다")
    void returnsZeroForNonPositiveDistance() {
        assertThat(calculator.estimateCalories(10, 0)).isZero();
        assertThat(calculator.estimateCalories(10, -100)).isZero();
    }

    @Test
    @DisplayName("체중이 없거나 0이면 예상 칼로리를 null로 반환한다")
    void returnsNullWhenWeightIsMissingOrInvalid() {
        assertThat(calculator.estimateCalories(null, 1_000)).isNull();
        assertThat(calculator.estimateCalories(0, 1_000)).isNull();
    }
}
