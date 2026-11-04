package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

public final class WalkMetricsCalculator {

    private static final double REFERENCE_WALK_MINUTES = 50.0;
    private static final double REFERENCE_SPEED_KMH = 5.0;
    private static final double UNKNOWN_BREED_DISTANCE_METERS = 4_000.0;
    private static final double TRANSPORT_COST_FACTOR = 2.557;
    private static final double BODY_WEIGHT_EXPONENT = 0.68;

    private WalkMetricsCalculator() {
    }

    public static String intensityLevel(int distanceMeters, double elapsedMinutes, double speedKmh,
            DatabaseDogBreedReference.Assessment breedAssessment, Integer ageYears) {
        double adjustment = 1.0;
        if (breedAssessment != null && "HIGHER".equals(breedAssessment.activityNeed())) {
            adjustment *= 1.25;
        }

        boolean senior = breedAssessment != null
                ? "SENIOR".equals(breedAssessment.seniorStatus())
                : ageYears != null && ageYears >= 10;
        if (senior) {
            adjustment *= 0.75;
        }

        double durationRatio = elapsedMinutes / (REFERENCE_WALK_MINUTES * adjustment);
        double distanceRatio = distanceMeters / (referenceDistanceMeters(breedAssessment) * adjustment);
        double speedRatio = speedKmh / (REFERENCE_SPEED_KMH * adjustment);
        double effortRatio = Math.max(durationRatio, Math.max(distanceRatio, speedRatio));

        if (effortRatio < 0.25) {
            return "VERY_LOW";
        }
        if (effortRatio < 0.5) {
            return "LOW";
        }
        if (effortRatio >= 1.75) {
            return "VERY_HIGH";
        }
        if (effortRatio >= 1.0) {
            return "HIGH";
        }
        return "GOOD";
    }

    public static Integer estimatedCaloriesKcal(Integer weightKg, long distanceMeters) {
        if (weightKg == null || weightKg <= 0) {
            return null;
        }
        if (distanceMeters <= 0) {
            return 0;
        }

        double estimate = TRANSPORT_COST_FACTOR
                * Math.pow(weightKg, BODY_WEIGHT_EXPONENT)
                * distanceMeters / 1_000.0;
        return (int) Math.min(Integer.MAX_VALUE, Math.round(estimate));
    }

    private static double referenceDistanceMeters(DatabaseDogBreedReference.Assessment breedAssessment) {
        if (breedAssessment == null) {
            return UNKNOWN_BREED_DISTANCE_METERS;
        }
        return switch (breedAssessment.sizeGroup()) {
            case "TOY_SMALL" -> 2_000.0;
            case "SMALL" -> 3_000.0;
            case "MEDIUM" -> 4_000.0;
            case "LARGE" -> 6_000.0;
            default -> UNKNOWN_BREED_DISTANCE_METERS;
        };
    }
}
