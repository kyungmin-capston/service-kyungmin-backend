package com.kyungmin.backend.service_kyungmin_backend.domain.pet.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CanineWalkCalorieCalculatorTest {

    private final CanineWalkCalorieCalculator calculator = new CanineWalkCalorieCalculator();

    @Test
    void estimatesCanineTransportEnergyFromWeightAndDistance() {
        assertThat(calculator.estimateCalories(10, 1_000)).isEqualTo(12);
    }

    @Test
    void returnsZeroForNonPositiveDistance() {
        assertThat(calculator.estimateCalories(10, 0)).isZero();
        assertThat(calculator.estimateCalories(10, -100)).isZero();
    }

    @Test
    void returnsNullWhenWeightIsMissingOrInvalid() {
        assertThat(calculator.estimateCalories(null, 1_000)).isNull();
        assertThat(calculator.estimateCalories(0, 1_000)).isNull();
    }
}
