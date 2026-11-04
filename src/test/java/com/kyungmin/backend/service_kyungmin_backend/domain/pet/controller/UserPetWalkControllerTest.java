package com.kyungmin.backend.service_kyungmin_backend.domain.pet.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetWalkService;

/** 월 범위의 일별 산책 통계 API 요청 바인딩, JSON 배열과 HTTP 오류 매핑을 검증한다. */
class UserPetWalkControllerTest {

    private UserPetWalkService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(UserPetWalkService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserPetWalkController(service)).build();
    }

    @Test
    @DisplayName("유효한 연도와 월로 조회하면 일별 산책 통계를 JSON 배열로 반환한다")
    void returnsDailyWalkSummaries() throws Exception {
        PetWalkDailySummaryDTO daily = new PetWalkDailySummaryDTO();
        daily.setWalkDate(LocalDate.of(2026, 10, 2));
        daily.setWalkCount(3L);
        daily.setTotalDistanceMeters(4_200L);
        daily.setTotalDurationSeconds(3_600L);
        daily.setAverageSpeedKmh(4.2);
        daily.setEstimatedCaloriesKcal(51);
        daily.setIntensityLevel("GOOD");
        when(service.getWalkSummary(7, 2026, 10)).thenReturn(List.of(daily));

        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026")
                        .param("month", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].walkDate").exists())
                .andExpect(jsonPath("$[0].walkCount").value(3))
                .andExpect(jsonPath("$[0].totalDistanceMeters").value(4_200))
                .andExpect(jsonPath("$[0].totalDurationSeconds").value(3_600))
                .andExpect(jsonPath("$[0].averageSpeedKmh").value(4.2))
                .andExpect(jsonPath("$[0].estimatedCaloriesKcal").value(51))
                .andExpect(jsonPath("$[0].intensityLevel").value("GOOD"));
    }

    @Test
    @DisplayName("산책 상세 조회는 레벨과 칼로리를 반환한다")
    void returnsWalkLevelInWalkDetails() throws Exception {
        UserPetWalkDetailDTO detail = new UserPetWalkDetailDTO();
        detail.setWalkId(11);
        detail.setLevel("GOOD");
        detail.setEstimatedCaloriesKcal(19);
        when(service.getWalk(11)).thenReturn(detail);

        mockMvc.perform(get("/api/pet-walks/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("GOOD"))
                .andExpect(jsonPath("$.estimatedCaloriesKcal").value(19));
    }

    @Test
    @DisplayName("산책 기록이 없는 월은 빈 JSON 배열을 반환한다")
    void returnsEmptyArrayWhenMonthHasNoWalks() throws Exception {
        when(service.getWalkSummary(7, 2026, 10)).thenReturn(List.of());

        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026")
                        .param("month", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("필수 월 파라미터가 없으면 Service 호출 없이 HTTP 400을 반환한다")
    void returnsBadRequestWhenRequiredParameterIsMissing() throws Exception {
        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("Service가 유효하지 않은 월을 거부하면 HTTP 400을 반환한다")
    void returnsBadRequestForInvalidPeriod() throws Exception {
        when(service.getWalkSummary(7, 2026, 13))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다."));

        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026")
                        .param("month", "13"))
                .andExpect(status().isBadRequest());

        verify(service).getWalkSummary(7, 2026, 13);
    }

    @Test
    @DisplayName("Service가 범위를 벗어난 연도를 거부하면 HTTP 400을 반환한다")
    void returnsBadRequestForOutOfRangeYear() throws Exception {
        when(service.getWalkSummary(7, 1_000_000_000, 10))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다."));

        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "1000000000")
                        .param("month", "10"))
                .andExpect(status().isBadRequest());

        verify(service).getWalkSummary(7, 1_000_000_000, 10);
    }

    @Test
    @DisplayName("월 파라미터가 숫자가 아니면 Service 호출 없이 HTTP 400을 반환한다")
    void returnsBadRequestForNonNumericMonth() throws Exception {
        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026")
                        .param("month", "october"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("반려동물을 찾을 수 없으면 HTTP 404를 반환한다")
    void returnsNotFoundWhenPetDoesNotExist() throws Exception {
        when(service.getWalkSummary(99, 2026, 10))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));

        mockMvc.perform(get("/api/pet-walks/pet/99/summary")
                        .param("year", "2026")
                        .param("month", "10"))
                .andExpect(status().isNotFound());
    }
}
