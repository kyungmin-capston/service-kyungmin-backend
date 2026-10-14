package com.kyungmin.backend.service_kyungmin_backend.domain.pet.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSummaryResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetWalkService;

/** 월별 산책 종합 기록 API의 요청 바인딩, JSON 응답과 HTTP 오류 매핑을 검증한다. */
class UserPetWalkControllerTest {

    private UserPetWalkService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(UserPetWalkService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserPetWalkController(service)).build();
    }

    @Test
    @DisplayName("유효한 연도와 월로 조회하면 월별 산책 통계를 JSON으로 반환한다")
    void returnsMonthlyWalkSummary() throws Exception {
        PetWalkSummaryResponseDTO response = new PetWalkSummaryResponseDTO(
                7, 2026, 10, 3, 4_200, 3_600, 4.2, 51, List.of());
        when(service.getWalkSummary(7, 2026, 10)).thenReturn(response);

        mockMvc.perform(get("/api/pet-walks/pet/7/summary")
                        .param("year", "2026")
                        .param("month", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.petId").value(7))
                .andExpect(jsonPath("$.walkCount").value(3))
                .andExpect(jsonPath("$.totalDistanceMeters").value(4_200))
                .andExpect(jsonPath("$.estimatedCaloriesKcal").value(51));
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
