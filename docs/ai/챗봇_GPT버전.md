# 건강 챗봇 — GPT(OpenAI API) 버전

공통 구조·API·가드레일은 [README.md](README.md)를 먼저 보세요. 이 문서는 **OpenAI API로 붙일 때 달라지는 점**만 다룹니다. 클라이언트 코드는 무료 버전과 같은 `OpenAiCompatibleLlmClient`를 쓰고, GPT에서만 가능한 기능 두 개를 추가합니다.

| GPT에서 추가하는 것 | 효과 |
|---|---|
| **Moderation API** (무료) | 욕설·자해·폭력 등 유해 입력을 LLM 호출 전에 차단 |
| **Structured Outputs** (`json_schema`, `strict: true`) | 응답이 `{category, answer}` 스키마를 반드시 따름 → 파싱 실패 거의 없음 |

## 1. 키 발급과 비용 관리

1. [platform.openai.com](https://platform.openai.com/) → **API keys** → 프로젝트 키 생성
2. **Billing**에서 선불 크레딧 충전 (최소 금액부터)
3. **Limits**에서 월 사용 한도(Usage limit)를 꼭 설정 — 키 유출이나 버그로 인한 과금 방지
4. 프로젝트 키는 이 서비스 전용으로 하나 만들고, 다른 용도와 섞지 않습니다

### 모델 선택

챗봇 답변은 짧고 근거 데이터가 프롬프트에 다 들어 있으므로 **mini/nano급 소형 모델**로 충분합니다. 큰 모델은 비용만 늘어납니다.

| 용도 | 권장 등급 | 예시 |
|---|---|---|
| 챗봇 | mini | `gpt-4o-mini` 또는 그 후속 mini 모델 |
| 산책 리포트 | mini 또는 nano | 짧은 요약이라 더 저렴한 모델 가능 |

모델명과 가격은 자주 바뀌므로 [Pricing 페이지](https://openai.com/api/pricing/)에서 확인 후 `LLM_CHAT_MODEL`로 지정합니다.

> 일부 최신 추론형 모델은 `temperature` 파라미터를 받지 않습니다. 공통 클라이언트는 `temperature`를 보내지 않는 것을 기본으로 합니다.

### 비용 추정 방법

질문 1회 ≈ 입력 1,500 토큰(시스템 프롬프트 + 펫 정보 + history 6개 + 질문) + 출력 300 토큰.

```
월 비용 ≈ (1,500 × 입력 단가 + 300 × 출력 단가) / 1,000,000 × 월 질문 수
```

소형 모델 기준으로 하루 수백 건 수준이면 월 몇 달러 이내입니다. 정확한 단가는 Pricing 페이지 값을 대입하세요.

## 2. 설정

```yaml
llm:
  provider: openai
  base-url: ${LLM_BASE_URL:https://api.openai.com/v1}
  api-key: ${LLM_API_KEY:}
  chat-model: ${LLM_CHAT_MODEL:gpt-4o-mini}
  report-model: ${LLM_REPORT_MODEL:gpt-4o-mini}
  timeout-seconds: 20
  enabled: ${LLM_ENABLED:true}
  moderation-enabled: ${LLM_MODERATION_ENABLED:true}
```

무료 버전에서 넘어올 때는 GitHub Secret `BACKEND_ENV`에서 아래만 바꾸면 됩니다.

```
LLM_PROVIDER=openai
LLM_BASE_URL=https://api.openai.com/v1
LLM_API_KEY=sk-proj-...
LLM_CHAT_MODEL=gpt-4o-mini
```

`LlmProperties`에 `provider`, `moderationEnabled` 필드를 추가하고, 아래 GPT 전용 기능은 `provider == openai`일 때만 켭니다.

## 3. Structured Outputs로 JSON 강제

무료 버전의 `json_object` 대신 스키마를 넘깁니다. `category`가 enum으로 고정되므로 오타·누락이 없습니다.

```java
private Map<String, Object> responseFormat() {
    if (!"openai".equals(props.provider())) {
        return Map.of("type", "json_object");            // Gemini 등
    }
    return Map.of(
        "type", "json_schema",
        "json_schema", Map.of(
            "name", "health_chat_reply",
            "strict", true,
            "schema", Map.of(
                "type", "object",
                "properties", Map.of(
                    "category", Map.of("type", "string",
                            "enum", List.of("HEALTH", "OFF_TOPIC", "EMERGENCY")),
                    "answer", Map.of("type", "string")),
                "required", List.of("category", "answer"),
                "additionalProperties", false)));
}
```

`OpenAiCompatibleLlmClient.complete()`에서 `response_format`에 이 값을 넣습니다. 산책 리포트는 스키마만 다르게 해서 같은 방식으로 씁니다([산책결과_AI리포트.md](산책결과_AI리포트.md)).

모델이 안전 정책으로 답을 거부하면 `choices[0].message.refusal`에 문자열이 들어옵니다. 이 경우 `BLOCKED`로 처리합니다.

```java
JsonNode msg = res.path("choices").path(0).path("message");
if (msg.hasNonNull("refusal")) {
    throw new LlmRefusalException(msg.get("refusal").asText());   // → BLOCKED
}
return msg.path("content").asText();
```

## 4. Moderation API (가드레일 3단계)

README 가드레일 순서의 **[3]** 에 해당합니다. 규칙 필터 다음, 본 LLM 호출 전에 부릅니다. Moderation 엔드포인트는 **무료**입니다.

```java
@Component
@RequiredArgsConstructor
public class ModerationGuard {

    private final LlmProperties props;
    private final RestClient openAiRestClient;   // base-url, Authorization 헤더 공유

    public boolean isFlagged(String text) {
        if (!"openai".equals(props.provider()) || !props.moderationEnabled()) {
            return false;
        }
        try {
            JsonNode res = openAiRestClient.post()
                    .uri("/moderations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model", "omni-moderation-latest", "input", text))
                    .retrieve()
                    .body(JsonNode.class);
            return res.path("results").path(0).path("flagged").asBoolean(false);
        } catch (RestClientException e) {
            return false;   // Moderation 장애로 챗봇 전체가 막히지 않게 통과 처리 (fail-open)
        }
    }
}
```

`HealthChatService`에 한 줄 추가:

```java
GuardDecision guard = inputGuard.check(req.getMessage());
if (guard.blocked()) return ChatResponseDTO.blocked(guard.category(), guard.message());
if (moderationGuard.isFlagged(req.getMessage())) {
    return ChatResponseDTO.blocked(Category.BLOCKED, GuardMessages.BLOCKED);
}
```

> 주의: Moderation은 "유해 콘텐츠" 탐지기이지 "주제 이탈" 탐지기가 아닙니다. "자바 코드 짜줘"는 통과합니다. 주제 제한은 여전히 LLM 분류(`OFF_TOPIC`)와 `OutputGuard`가 담당합니다.

## 5. (선택) Function Calling으로 확장

지금 설계는 서버가 펫 정보를 **항상 먼저** 프롬프트에 넣습니다. 나중에 "이번 주 산책량 어때?" 같은 질문까지 챗봇에서 받고 싶다면, 매번 산책 데이터를 넣는 대신 GPT의 tools 기능으로 필요할 때만 조회하게 할 수 있습니다.

```json
"tools": [{
  "type": "function",
  "function": {
    "name": "get_weekly_walk_summary",
    "description": "선택된 반려견의 최근 7일 산책 횟수, 총 거리(m), 총 시간(분)",
    "parameters": { "type": "object", "properties": {}, "additionalProperties": false }
  }
}]
```

- 모델이 `tool_calls`를 돌려주면 서버가 `UserPetWalkRepository`로 조회 → 결과를 `role: tool` 메시지로 넣고 한 번 더 호출
- 호출이 2번이 되어 비용·지연이 늘어나므로 **MVP에서는 넣지 않습니다.** 펫 ID는 서버가 요청에서 고정하므로 모델이 남의 펫을 조회할 수 없게 함수에 `petId` 파라미터를 두지 않습니다.

## 6. 데이터 정책

- OpenAI API 입력은 기본적으로 모델 학습에 쓰이지 않습니다(남용 감시 목적의 일정 기간 보관은 있음). 최신 정책은 OpenAI 문서에서 확인하세요.
- 그래도 무료 버전과 같은 원칙으로 **사용자 개인정보(이름·이메일·userId)와 GPS 좌표는 보내지 않습니다.**

## 7. 무료 버전과 코드 차이 요약

| 위치 | 무료(Gemini) | GPT |
|---|---|---|
| `OpenAiCompatibleLlmClient` | `response_format: json_object` | `json_schema` strict + `refusal` 처리 |
| `ModerationGuard` | 비활성 | 활성 |
| 사용자별 요청 제한 | 필수 (무료 한도 보호) | 권장 (비용 보호) |
| `RuleBasedFallback` | 권장 | 선택 |
| 나머지 (가드레일, 프롬프트, API, 프론트) | 동일 | 동일 |

## 8. 체크리스트

- [ ] 프로젝트 전용 API 키 발급, 월 사용 한도 설정
- [ ] `LLM_PROVIDER=openai`로 Structured Outputs 응답 확인
- [ ] Moderation: 욕설/폭력 문장 입력 시 `BLOCKED` 확인, Moderation 장애 시 챗봇이 계속 동작하는지 확인
- [ ] README의 가드레일 테스트 케이스 통과
- [ ] OpenAI 대시보드 Usage에서 실제 질문당 토큰 확인 후 비용 재계산
