package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class FlexibleLocalDateTimeDeserializerTest {

    @Test
    void 날짜만_입력하면_자정의_LocalDateTime으로_변환한다() {
        assertThat(FlexibleLocalDateTimeDeserializer.parse("2026-10-28"))
                .isEqualTo(LocalDateTime.of(2026, 10, 28, 0, 0));
    }

    @Test
    void 날짜와_시간_입력을_그대로_유지한다() {
        assertThat(FlexibleLocalDateTimeDeserializer.parse("2026-10-28T15:30:00"))
                .isEqualTo(LocalDateTime.of(2026, 10, 28, 15, 30));
    }

    @Test
    void 올바르지_않은_날짜_형식은_명확한_오류를_낸다() {
        assertThatThrownBy(() -> FlexibleLocalDateTimeDeserializer.parse("2026/10/28"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("date must be yyyy-MM-dd or yyyy-MM-dd'T'HH:mm:ss");
    }

    @Test
    void 요청_JSON의_날짜_전용_문자열을_LocalDateTime으로_변환한다() throws Exception {
        DailyWalkReportRequestDTO request = new ObjectMapper().readValue(
                "{\"petId\":3,\"date\":\"2026-10-28\"}", DailyWalkReportRequestDTO.class);

        assertThat(request.getDate()).isEqualTo(LocalDateTime.of(2026, 10, 28, 0, 0));
    }
}
