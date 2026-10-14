package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doAnswer;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmClient;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.WalkAiReportRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

class WalkReportServiceTest {

    private final UserPetWalkRepository walkRepository = mock(UserPetWalkRepository.class);
    private final WalkAiReportRepository reportRepository = mock(WalkAiReportRepository.class);
    private final WalkReportWriter reportWriter = mock(WalkReportWriter.class);
    private final LlmClient llmClient = mock(LlmClient.class);
    private final LlmProperties llmProperties = new LlmProperties(
            "test", "http://localhost", "key", "chat", "report-model", 5, true);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserPetWalk walk = mock(UserPetWalk.class);
    private final UserPet pet = mock(UserPet.class);
    private final User user = mock(User.class);

    private WalkReportService service;

    @BeforeEach
    void setUp() {
        service = new WalkReportService(walkRepository, reportRepository, reportWriter, llmClient,
                llmProperties, objectMapper, new ByteArrayResource(
                        "Walk report {{FACTS_JSON}}".getBytes(StandardCharsets.UTF_8)));
        when(walkRepository.findReportSourceById(42)).thenReturn(Optional.of(walk));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
                eq(7), any(LocalDate.class), any(LocalDate.class))).thenReturn(List.of());
        when(walk.getId()).thenReturn(42);
        when(walk.getPet()).thenReturn(pet);
        when(walk.getDistance()).thenReturn(1800);
        when(walk.getStartAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 0));
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 32));
        when(walk.getWalkDate()).thenReturn(LocalDate.of(2026, 10, 14));
        when(pet.getId()).thenReturn(7);
        when(pet.getPetName()).thenReturn("초코");
        when(pet.getPetWeight()).thenReturn(8);
        when(pet.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(3);
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.empty());
        when(reportWriter.upsert(anyInt(), any(), anyString(), anyString(), any()))
                .thenAnswer(invocation -> savedReport(walk, invocation.getArgument(1),
                        invocation.getArgument(2), invocation.getArgument(3)));
    }

        // 산책 수치 facts를 확인하고, 생성 출처와 모델명까지 저장 경계에 전달되는지 검증합니다.
    @Test
    void facts를_계산해_AI_리포트를_저장한다() {
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"오늘 걸었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(3, 42));

        assertThat(response.getSource()).isEqualTo("AI");
        assertThat(response.getLevel()).isEqualTo("GOOD");
        assertThat(response.getPetName()).isEqualTo("초코");
        assertThat(response.getDisclaimer()).contains("수의사");
        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue().get(0).content())
                .contains("\"todayDistanceKm\":1.8", "\"todayMinutes\":32", "\"weightKg\":8")
                .doesNotContain("recent7DaysAvgDistanceKm");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("AI"), eq("report-model"));
    }

        // 모델 호출 실패가 API 실패로 번지지 않고 규칙 기반 결과로 저장되는지 확인합니다.
    @Test
    void LLM_실패면_RULE_리포트를_저장한다() {
        when(llmClient.complete(eq("report-model"), anyList())).thenThrow(new IllegalStateException("offline"));

        var response = service.getOrCreate(new WalkReportRequestDTO(3, 42));

        assertThat(response.getSource()).isEqualTo("RULE");
        assertThat(response.getSummary()).contains("1.8km", "32분");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("RULE"), eq(null));
    }

        // walkId가 다른 사용자 소유일 때 LLM을 호출하기 전에 요청을 거부하는지 검증합니다.
    @Test
    void 다른_사용자의_산책은_모델을_호출하지_않는다() {
        assertThatThrownBy(() -> service.getOrCreate(new WalkReportRequestDTO(99, 42)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Not your walk");

        verify(llmClient, never()).complete(anyString(), anyList());
    }

        // 재시도 간격이 지난 RULE 결과는 AI 결과로 교체되는지 확인합니다.
    @Test
    void 하루_지난_RULE_리포트는_AI로_재시도한다() {
        WalkAiReport prior = savedReport(walk,
                new WalkReportService.ReportContent("템플릿", "기존 내용", List.of("물을 주세요")),
                "GOOD", "RULE");
        prior.setCreatedAt(LocalDateTime.now().minusDays(2));
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.of(prior));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"다시 산책했어요\",\"summary\":\"오늘도 걸었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(3, 42));

        assertThat(response.getSource()).isEqualTo("AI");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("AI"), eq("report-model"));
    }

        // 재시도도 실패하면 시각을 갱신해 24시간 동안 추가 LLM 호출을 막는지 확인합니다.
        @Test
        void 실패한_RULE_재시도는_24시간_동안_다시_시도하지_않는다() {
                WalkAiReport prior = savedReport(walk,
                                new WalkReportService.ReportContent("템플릿", "기존 내용", List.of("물을 주세요")),
                                "GOOD", "RULE");
                prior.setCreatedAt(LocalDateTime.now().minusDays(2));
                when(reportRepository.findByWalkId(42)).thenReturn(Optional.of(prior));
                when(llmClient.complete(eq("report-model"), anyList())).thenThrow(new IllegalStateException("offline"));
                doAnswer(invocation -> {
                        prior.setCreatedAt(LocalDateTime.now());
                        return null;
                }).when(reportWriter).markRetryAttempt(42);

                assertThat(service.getOrCreate(new WalkReportRequestDTO(3, 42)).getSource()).isEqualTo("RULE");
                assertThat(service.getOrCreate(new WalkReportRequestDTO(3, 42)).getSource()).isEqualTo("RULE");

                verify(reportWriter).markRetryAttempt(42);
                verify(llmClient).complete(eq("report-model"), anyList());
        }

    private static WalkAiReport savedReport(UserPetWalk walk, WalkReportService.ReportContent content,
            String level, String source) {
        WalkAiReport report = new WalkAiReport();
        report.setWalk(walk);
        report.setHeadline(content.headline());
        report.setSummary(content.summary());
        report.setTips(content.encodedTips());
        report.setLevel(level);
        report.setSource(source);
        report.setCreatedAt(LocalDateTime.now());
        return report;
    }
}