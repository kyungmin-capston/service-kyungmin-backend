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
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.DogBreed;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmClient;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmMessage;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.llm.LlmProperties;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.WalkAiReportRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.DogBreedRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkDailySummaryDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.mapper.UserPetWalkMapper;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetWalkService;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.DailyWalkReportRequestDTO;

class WalkReportServiceTest {

    private final UserPetWalkRepository walkRepository = mock(UserPetWalkRepository.class);
    private final WalkAiReportRepository reportRepository = mock(WalkAiReportRepository.class);
    private final DogBreedRepository breedRepository = mock(DogBreedRepository.class);
    private final DatabaseDogBreedReference dogBreedReference = new DatabaseDogBreedReference(breedRepository);
    private final WalkReportWriter reportWriter = mock(WalkReportWriter.class);
    private final LlmClient llmClient = mock(LlmClient.class);
    private final LlmProperties llmProperties = new LlmProperties(
            "test", "http://localhost", "key", "chat", "report-model", 5, true);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserPetWalkMapper walkMapper = mock(UserPetWalkMapper.class);
    private final UserPetWalkService userPetWalkService = mock(UserPetWalkService.class);
    private final UserPetWalk walk = mock(UserPetWalk.class);
    private final UserPet pet = mock(UserPet.class);

    private WalkReportService service;

    @BeforeEach
    void setUp() {
        service = new WalkReportService(walkRepository, reportRepository, reportWriter, dogBreedReference, llmClient,
                llmProperties, objectMapper, new ByteArrayResource(
                        "Walk report {{FACTS_JSON}}".getBytes(StandardCharsets.UTF_8)),
                new ByteArrayResource("Daily report {{FACTS_JSON}}".getBytes(StandardCharsets.UTF_8)),
                walkMapper, userPetWalkService);
        when(breedRepository.findAll()).thenReturn(List.of(
            dogBreed("maltese", "말티즈", "maltese", "TOY_SMALL", 11, 4, "TYPICAL"),
            dogBreed("golden-retriever", "골든 리트리버", "golden retriever|골든리트리버", "LARGE", 8, 34, "TYPICAL"),
            dogBreed("cavalier", "카발리에 킹 찰스 스패니얼", "cavalier king charles spaniel", "SMALL", 10, 10, "TYPICAL"),
            dogBreed("border-collie", "보더 콜리", "border collie|보더콜리", "MEDIUM", 9, 23, "HIGHER")));
        when(walkRepository.findReportSourceById(42)).thenReturn(Optional.of(walk));
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
                eq(7), any(LocalDate.class), any(LocalDate.class))).thenReturn(List.of());
        when(walk.getId()).thenReturn(42);
        when(walk.getPet()).thenReturn(pet);
        when(walk.getDistance()).thenReturn(1800);
        when(walk.getAverageSpeed()).thenReturn(3);
        when(walk.getStartAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 0));
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 32));
        when(walk.getWalkDate()).thenReturn(LocalDate.of(2026, 10, 14));
        when(pet.getId()).thenReturn(7);
        when(pet.getPetName()).thenReturn("초코");
        when(pet.getPetWeight()).thenReturn(8);
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.empty());
        when(reportWriter.upsert(anyInt(), any(), anyString(), anyString(), any()))
                .thenAnswer(invocation -> {
                    Integer walkId = invocation.getArgument(0);
                    UserPetWalk reportWalk = walkRepository.findReportSourceById(walkId).orElse(walk);
                    return savedReport(reportWalk, invocation.getArgument(1),
                            invocation.getArgument(2), invocation.getArgument(3));
                });
    }

    @Test
    void 하루_리포트는_산책목록과_산책별_리포트_및_합산_수치를_반환한다() {
        UserPetWalk secondWalk = mock(UserPetWalk.class);
        when(secondWalk.getId()).thenReturn(43);
        when(secondWalk.getPet()).thenReturn(pet);
        when(secondWalk.getDistance()).thenReturn(1200);
        when(secondWalk.getAverageSpeed()).thenReturn(3);
        when(secondWalk.getStartAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 17, 0));
        when(secondWalk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 17, 20));
        when(secondWalk.getWalkDate()).thenReturn(LocalDate.of(2026, 10, 14));
        when(walkRepository.findByPetIdAndWalkDateOrderByStartAtAsc(7, LocalDate.of(2026, 10, 14)))
                .thenReturn(List.of(walk, secondWalk));
        when(userPetWalkService.getDailyWalkSummary(7, LocalDate.of(2026, 10, 14)))
                .thenReturn(new PetWalkDailySummaryDTO(
                        LocalDate.of(2026, 10, 14), 2L, 3000L, 3120L, 3.5, 51, "GOOD"));
        when(walkRepository.findReportSourceById(43)).thenReturn(Optional.of(secondWalk));
        when(reportRepository.findByWalkId(43)).thenReturn(Optional.empty());
        when(walkMapper.toResponse(walk)).thenReturn(new UserPetWalkDTO(42, 7, 1800, 3,
                LocalDateTime.of(2026, 10, 14, 10, 0), LocalDateTime.of(2026, 10, 14, 10, 32),
                LocalDate.of(2026, 10, 14), null, null));
        when(walkMapper.toResponse(secondWalk)).thenReturn(new UserPetWalkDTO(43, 7, 1200, 3,
                LocalDateTime.of(2026, 10, 14, 17, 0), LocalDateTime.of(2026, 10, 14, 17, 20),
                LocalDate.of(2026, 10, 14), null, null));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"summary\":\"기분 좋은 하루였어요.\",\"tips\":[\"물을 챙겨 주세요\"]}");

        var response = service.getOrCreateDailyReport(new DailyWalkReportRequestDTO(7,
                LocalDateTime.of(2026, 10, 14, 0, 0)));

        assertThat(response.walks()).hasSize(2);
        assertThat(response.walks()).extracting("estimatedCaloriesKcal").containsExactly(19, 13);
        assertThat(response.walks()).extracting("level").containsExactly("GOOD", "GOOD");
        assertThat(response.walkReports()).hasSize(2);
        assertThat(response.walkReports()).extracting("walkId").containsExactly(42, 43);
        assertThat(response.walkReports()).extracting("estimatedCaloriesKcal").containsExactly(19, 13);
        assertThat(response.walkCount()).isEqualTo(2);
        assertThat(response.totalDistanceMeters()).isEqualTo(3000);
        assertThat(response.totalMinutes()).isEqualTo(52);
        assertThat(response.averageSpeedKmh()).isEqualTo(3.5);
        assertThat(response.intensityLevel()).isEqualTo("GOOD");
        assertThat(response.estimatedCaloriesKcal()).isEqualTo(51);
        assertThat(response.source()).isEqualTo("AI");
        assertThat(response.summary()).contains("3.0km", "52분", "2회", "기분 좋은 하루였어요.");
    }

    @Test
    void 펫의_최신_저장_리포트를_생성없이_조회한다() {
        WalkAiReport report = savedReport(walk,
                new WalkReportService.ReportContent("headline", "1.8km 산책 요약", List.of("물을 챙겨 주세요")),
                "GOOD", "AI");
        when(reportRepository.findFirstByWalk_Pet_IdOrderByWalk_StartAtDesc(7))
                .thenReturn(Optional.of(report));

        var response = service.findLatestExistingForPet(7);

        assertThat(response).isPresent();
        assertThat(response.get().getWalkId()).isEqualTo(42);
        assertThat(response.get().getSummary()).contains("1.8km");
        assertThat(response.get().getTips()).contains("물을 챙겨 주세요");
        assertThat(response.get().getSource()).isEqualTo("AI");
        verify(llmClient, never()).complete(anyString(), anyList());
    }

        // 산책 수치 facts를 확인하고, 생성 출처와 모델명까지 저장 경계에 전달되는지 검증합니다.
    @Test
    void facts를_계산해_AI_리포트를_저장한다() {
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"오늘 걸었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSource()).isEqualTo("AI");
        assertThat(response.getLevel()).isEqualTo("GOOD");
        assertThat(response.getEstimatedCaloriesKcal()).isEqualTo(19);
        assertThat(response.getPetName()).isEqualTo("초코");
        assertThat(response.getHeadline()).isEqualTo("초코와 기분 좋게 걸었어요");
        assertThat(response.getSummary()).contains("1.8km", "32분", "3.4km/h", "오늘 걸었어요.");
        assertThat(response.getDisclaimer()).contains("수의사");
        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue()).extracting(LlmMessage::role).containsExactly("system", "user");
        assertThat(messages.getValue().get(0).content())
                .contains("\"todayDistanceKm\":1.8", "\"todayMinutes\":32", "\"weightKg\":8")
                .doesNotContain("recent7DaysAvgDistanceKm");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("AI"), eq("report-model"));
    }

    @Test
    void headline은_이름의_받침에_맞는_조사를_사용한다() {
        when(pet.getPetName()).thenReturn("콩");
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"오늘 걸었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getHeadline()).isEqualTo("콩이와 기분 좋게 걸었어요");
    }

    @Test
    void AI_응답에_headline이_없어도_서버에서_제목을_생성한다() {
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"summary\":\"기분 좋은 산책이었어요.\",\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSource()).isEqualTo("AI");
        assertThat(response.getHeadline()).isEqualTo("초코와 기분 좋게 걸었어요");
    }

    @Test
    void 산책시간에_따라_level을_5단계로_분류한다() {
        int[] minutes = { 5, 15, 32, 75, 100 };
        String[] expectedLevels = { "VERY_LOW", "LOW", "GOOD", "HIGH", "VERY_HIGH" };

        for (int i = 0; i < minutes.length; i++) {
            when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 0).plusMinutes(minutes[i]));
            when(walk.getDistance()).thenReturn(minutes[i] == 5 ? 50 : minutes[i] * 40);
            when(llmClient.complete(eq("report-model"), anyList()))
                    .thenReturn("{\"headline\":\"견종과 산책했어요\",\"summary\":\"오늘 걸었어요.\","
                            + "\"tips\":[\"물을 주세요\"]}");

            var response = service.getOrCreate(new WalkReportRequestDTO(42));

            assertThat(response.getLevel()).isEqualTo(expectedLevels[i]);
            assertThat(response.getHeadline()).startsWith("초코").doesNotContain("견종");
        }
    }

    @Test
    void 절대거리와_평균속도가_높으면_level이_높아진다() {
        when(walk.getDistance()).thenReturn(5000);
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 32));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getLevel()).isEqualTo("VERY_HIGH");
    }

    @Test
    void 짧은_산책의_속도를_실제_경과초로_계산한다() {
        when(walk.getDistance()).thenReturn(100);
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 0, 30));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"summary\":\"즐거운 산책이었어요.\",\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue().get(0).content()).contains("\"todaySpeedKmh\":12.0");
        assertThat(response.getSummary()).contains("12.0km/h");
    }

    @Test
    void 견종_체격에_따라_같은_거리를_다른_부담도로_판정한다() {
        when(walk.getDistance()).thenReturn(2500);
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 40));
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(4));
        when(pet.getPetBreed()).thenReturn("말티즈");
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var smallBreedResponse = service.getOrCreate(new WalkReportRequestDTO(42));

        when(pet.getPetBreed()).thenReturn("골든 리트리버");
        var largeBreedResponse = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(smallBreedResponse.getLevel()).isEqualTo("HIGH");
        assertThat(largeBreedResponse.getLevel()).isEqualTo("GOOD");
    }

    @Test
    void 견종_활동량과_나이에_따라_같은_산책의_부담도를_보정한다() {
        when(walk.getDistance()).thenReturn(1800);
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 45));
        when(pet.getPetBreed()).thenReturn("골든 리트리버");
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(4));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var adultResponse = service.getOrCreate(new WalkReportRequestDTO(42));

        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(9));
        var seniorResponse = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(adultResponse.getLevel()).isEqualTo("GOOD");
        assertThat(seniorResponse.getLevel()).isEqualTo("HIGH");
    }

    @Test
    void 활동량이_높은_견종은_같은_산책의_상대_부담도가_낮아진다() {
        when(walk.getDistance()).thenReturn(3000);
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 11, 0));
        when(pet.getPetBreed()).thenReturn("보더 콜리");
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(4));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getLevel()).isEqualTo("GOOD");
        assertThat(response.getSummary()).contains("활동량이 높은 견종이라");
    }

    @Test
    void 기존_AI_리포트도_펫이름과_새_level_기준으로_응답한다() {
        when(walk.getEndAt()).thenReturn(LocalDateTime.of(2026, 10, 14, 10, 15));
        WalkAiReport prior = savedReport(walk,
                new WalkReportService.ReportContent("골든 리트리버와 산책", "기존 요약", List.of("물을 주세요")),
                "GOOD", "AI");
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.of(prior));

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getHeadline()).isEqualTo("초코와 활기차게 걸었어요");
        assertThat(response.getHeadline()).doesNotContain("골든 리트리버");
        assertThat(response.getLevel()).isEqualTo("HIGH");
        verify(llmClient, never()).complete(anyString(), anyList());
    }

        @Test
        void 견종_나이_체중_참고_판정을_AI_facts에_전달한다() {
        when(pet.getPetBreed()).thenReturn("Golden Retriever");
        when(pet.getPetWeight()).thenReturn(40);
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(9));
        when(llmClient.complete(eq("report-model"), anyList()))
            .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                + "\"tips\":[\"물을 주세요\"]}");

        service.getOrCreate(new WalkReportRequestDTO(42));

        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue().get(0).content())
            .contains("\"breed\":\"Golden Retriever\"")
            .contains("\"breedReferenceName\":\"골든 리트리버\"")
            .contains("\"seniorReferenceStatus\":\"SENIOR\"")
            .contains("\"weightReferenceStatus\":\"ABOVE_REFERENCE_MAX\"");
        }

        @Test
        void 미등록_견종은_노령과_체중을_추정하지_않는다() {
        when(pet.getPetBreed()).thenReturn("알 수 없는 품종");
        when(pet.getPetWeight()).thenReturn(40);
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(9));
        when(llmClient.complete(eq("report-model"), anyList()))
            .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                + "\"tips\":[\"물을 주세요\"]}");

        service.getOrCreate(new WalkReportRequestDTO(42));

        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue().get(0).content())
            .contains("\"breedReferenceStatus\":\"UNSUPPORTED_BREED\"")
            .doesNotContain("seniorReferenceStatus", "weightReferenceStatus");
        }

    @Test
    void 활동량이_높은_견종_참고값을_AI에_전달한다() {
        when(pet.getPetBreed()).thenReturn("보더콜리");
        when(pet.getPetWeight()).thenReturn(20);
        when(pet.getPetBirth()).thenReturn(LocalDate.now().minusYears(4));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"즐거운 산책이었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        ArgumentCaptor<List<LlmMessage>> messages = ArgumentCaptor.forClass(List.class);
        verify(llmClient).complete(eq("report-model"), messages.capture());
        assertThat(messages.getValue().get(0).content()).contains("\"breedActivityNeed\":\"HIGHER\"");
        assertThat(response.getSummary()).contains("활동량이 높은 견종이라 컨디션에 맞춰 산책이나 놀이 시간을 더 챙겨 주세요.");
    }

    @Test
    void 최근_7일_평균은_정확한_시간창의_이전_산책만_포함한다() {
        UserPetWalk boundaryWalk = historyWalk(40, LocalDateTime.of(2026, 10, 7, 10, 0), 1200);
        UserPetWalk previousWalk = historyWalk(41, LocalDateTime.of(2026, 10, 13, 10, 0), 1400);
        UserPetWalk futureSameDayWalk = historyWalk(43, LocalDateTime.of(2026, 10, 14, 11, 0), 10000);
        UserPetWalk outsideWindowWalk = historyWalk(44, LocalDateTime.of(2026, 10, 7, 9, 59), 10000);
        when(walkRepository.findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
                eq(7), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(walk, boundaryWalk, previousWalk, futureSameDayWalk, outsideWindowWalk));
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"headline\":\"산책 잘했어요\",\"summary\":\"평균과 비교했어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSummary())
            .contains("1.8km", "32분", "최근 7일 2회 산책 평균(1.3km)", "38% 더 걸었어요");
    }

        // 모델 호출 실패가 API 실패로 번지지 않고 규칙 기반 결과로 저장되는지 확인합니다.
    @Test
    void LLM_실패면_RULE_리포트를_저장한다() {
        when(llmClient.complete(eq("report-model"), anyList())).thenThrow(new IllegalStateException("offline"));

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSource()).isEqualTo("RULE");
        assertThat(response.getSummary()).contains("1.8km", "32분");
        assertThat(response.getTips())
            .hasSize(3)
            .contains("귀가 후 물을 챙겨 주세요", "발바닥과 발가락 사이에 상처나 이물질이 없는지 살펴봐 주세요");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("RULE"), eq(null));
    }

    @Test
    void AI_요약에_임의_숫자가_포함되면_RULE_리포트로_대체한다() {
        when(llmClient.complete(eq("report-model"), anyList()))
                .thenReturn("{\"summary\":\"오늘은 1.8km를 걸었어요.\","
                        + "\"tips\":[\"물을 주세요\"]}");

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSource()).isEqualTo("RULE");
        assertThat(response.getSummary()).contains("1.8km", "32분").doesNotContain("오늘은");
        verify(reportWriter).upsert(eq(42), any(), eq("GOOD"), eq("RULE"), eq(null));
    }

    @Test
    void 과거_AI_캐시의_숫자_서술은_응답에서_제거한다() {
        String factualSummary = "오늘 1.8km를 32분 동안 걸었어요. 평균 속도는 3.4km/h예요.";
        WalkAiReport prior = savedReport(walk,
                new WalkReportService.ReportContent("기존 제목", factualSummary + " 추가로 42분 더 걸었어요.",
                        List.of("물을 2번 나눠 주세요", "물을 주세요")),
                "GOOD", "AI");
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.of(prior));

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSummary()).isEqualTo(factualSummary);
        assertThat(response.getTips()).containsExactly("물을 주세요");
        verify(llmClient, never()).complete(anyString(), anyList());
    }

    @Test
    void 기존_RULE_요약도_최신_거리_및_시간으로_갱신한다() {
        WalkAiReport prior = savedReport(walk,
                new WalkReportService.ReportContent("가볍게 다녀온 산책이에요",
                        "오늘 0.0km를 1분 동안 걸었어요.", List.of("물을 주세요")),
                "LOW", "RULE");
        when(reportRepository.findByWalkId(42)).thenReturn(Optional.of(prior));
        when(reportWriter.refreshRule(eq(42), any(), eq("GOOD"))).thenAnswer(invocation -> {
            WalkReportService.ReportContent refreshed = invocation.getArgument(1);
            prior.setHeadline(refreshed.headline());
            prior.setSummary(refreshed.summary());
            prior.setTips(refreshed.encodedTips());
            prior.setLevel(invocation.getArgument(2));
            return prior;
        });

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

        assertThat(response.getSource()).isEqualTo("RULE");
        assertThat(response.getSummary()).contains("1.8km", "32분").doesNotContain("0.0km");
        verify(llmClient, never()).complete(anyString(), anyList());
        verify(reportWriter).refreshRule(eq(42), any(), eq("GOOD"));
    }

        // DB에 없는 walkId는 LLM을 호출하지 않고 거부하는지 검증합니다.
        @Test
        void 존재하지_않는_walkId는_모델을_호출하지_않는다() {
            when(walkRepository.findReportSourceById(404)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getOrCreate(new WalkReportRequestDTO(404)))
                .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("UserPetWalk not found");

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

        var response = service.getOrCreate(new WalkReportRequestDTO(42));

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
                when(reportWriter.refreshRule(eq(42), any(), eq("GOOD"))).thenReturn(prior);
                doAnswer(invocation -> {
                        prior.setCreatedAt(LocalDateTime.now());
                        return null;
                }).when(reportWriter).markRetryAttempt(42);

                assertThat(service.getOrCreate(new WalkReportRequestDTO(42)).getSource()).isEqualTo("RULE");
                assertThat(service.getOrCreate(new WalkReportRequestDTO(42)).getSource()).isEqualTo("RULE");

                verify(reportWriter).markRetryAttempt(42);
                verify(llmClient).complete(eq("report-model"), anyList());
        }

    private static DogBreed dogBreed(String code, String canonical, String aliases, String size, int seniorAge,
            int maxWeight, String activityNeed) {
        DogBreed breed = new DogBreed();
        breed.setBreedCode(code);
        breed.setCanonicalName(canonical);
        breed.setAliases(aliases);
        breed.setSizeGroup(size);
        breed.setSeniorAgeThresholdYears(seniorAge);
        breed.setReferenceMaxWeightKg(maxWeight);
        breed.setActivityNeed(activityNeed);
        return breed;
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

    private static UserPetWalk historyWalk(Integer id, LocalDateTime startAt, Integer distance) {
        UserPetWalk historyWalk = mock(UserPetWalk.class);
        when(historyWalk.getId()).thenReturn(id);
        when(historyWalk.getStartAt()).thenReturn(startAt);
        when(historyWalk.getDistance()).thenReturn(distance);
        return historyWalk;
    }
}