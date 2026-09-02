# 건강 챗봇 MVP 계획

뉴먼 설정 탭(교정, NER, RAG, Query Refinement, 프롬프트 빌드, 추론)은 **이번 범위에서 제외**합니다. 산책·몸무게·알레르기는 문서 검색이 아니라 DB 조회여야 하기 때문입니다.

## 목표

유저가 `/ai`에서 펫을 고른 뒤, 예를 들어 아래처럼 물으면 **우리 DB 숫자/알레르기**를 근거로 답하게 합니다.

- 이번 주 운동량이 어떤지
- 이 음식 줘도 되는지 (알레르기 + 금지 목록)

LLM은 문장만 만들고, 사실 판단은 Java 도구가 합니다.

## 아키텍처

핵심은 한 줄입니다. **숫자와 금지 여부는 우리 서버가 DB에서 꺼내고, LLM은 그걸 한국어 문장으로만 바꿉니다.** 모델이 산책 거리나 “치즈 괜찮다”를 스스로 지어내면 안 됩니다.

### 왜 이렇게 나누나

일반적인 챗봇은 유저 질문을 모델에 그대로 던집니다. 그러면 모델이 학습된 지식으로 답하기 때문에, 우리 강아지의 이번 주 8.2km나 알레르기(우유)를 모릅니다.

이 봇은 건강 데이터 챗봇이라서 순서가 반대입니다.

1. 서버가 먼저 “이 유저, 이 펫”의 프로필·산책·음식 안전 결과를 조회한다
2. 그 결과(facts)를 질문과 함께 모델에 넣는다
3. 모델은 facts에 있는 내용만 말로 풀어 준다

그래서 아래 그림의 `ChatTools`가 RAG(문서 검색)가 아닙니다. 이미 있는 `user_pet`, `user_pet_walk` 테이블을 읽는 **조회 함수**입니다.

### 구성 요소가 하는 일

| 이름 | 어디에 있나 | 하는 일 |
|---|---|---|
| **AIScreen** | 프론트 `/ai` | 채팅창. 펫 고르기, 메시지 보여 주기, 전송. LLM을 직접 부르지 않음 |
| **ChatController** | 백엔드 API | HTTP 입구. 세션 만들기, 메시지 목록, 새 메시지 받기 |
| **ChatOrchestrator** | 백엔드 서비스 | 한 턴의 지휘자. 도구 호출 → facts 조립 → LLM 호출 → 가드레일 → 저장 |
| **ChatTools** | 백엔드 서비스 | DB 조회 3종: 프로필, 산책 합계, 음식 안전 |
| **LlmClient** | 백엔드 인터페이스 | 모델 호출만 담당. `stub` / OpenAI / Claude / Gemini로 갈아끼움 |
| **PostgreSQL** | DB | 펫·산책은 기존 테이블. 대화는 `chat_session`, `chat_message`에 저장 |

프론트는 “누구의 어떤 펫에게, 무슨 말을 했는지”만 보냅니다. 산책 합계를 계산하거나 금지 음식을 판정하는 로직은 전부 서버에 있습니다.

### 한 턴이 실제로 흐르는 순서

유저가 `/ai`에서 펫 “초코”를 고르고 `"이번 주 운동량 어때? 치즈 줘도 돼?"`를 보냈다고 가정합니다.

```mermaid
sequenceDiagram
  participant UI as AIScreen
  participant API as ChatController
  participant Orch as ChatOrchestrator
  participant Tools as ChatTools
  participant LLM as LlmClient
  participant DB as PostgreSQL

  UI->>API: POST /api/chats/sessions/{id}/messages
  API->>Orch: userId, petId, text
  Orch->>Tools: profile, walkSummary, optional foodCheck
  Tools->>DB: user_pet, user_pet_walk
  Orch->>LLM: persona + prompt + facts + history
  LLM-->>Orch: reply
  Orch->>DB: save messages
  Orch-->>UI: assistant message
```

1. **화면**  
   로그인 유저 + 선택한 펫 + 입력 문장을 `POST /api/chats/sessions/{id}/messages`로 보냅니다.

2. **API**  
   세션이 그 유저 것인지, 펫이 그 유저 것인지 확인한 뒤 오케스트레이터에 넘깁니다.

3. **오케스트레이터 → 도구**  
   모델에게 “뭘 조회할지” 묻지 않습니다. 서버가 정해 둔 규칙으로 조회합니다.
   - 매번: 초코 프로필(이름, 생일, 몸무게, 알레르기) + 최근 7일 산책 합계(횟수, 거리, 시간)
   - 질문에 음식·간식 뉘앙스가 있으면: `치즈`를 알레르기·금지 목록과 대조 → `금지` / `주의` / `정보없음`

4. **도구 → DB**  
   `user_pet`에서 몸무게·알레르기, `user_pet_walk`에서 기간 내 거리·시간을 읽습니다. GPS 포인트 원본은 넣지 않고 합계만 만듭니다.

5. **오케스트레이터 → LLM**  
   모델에 넣는 것은 대략 네 덩어리입니다.
   - 페르소나: “반려동물 건강 도우미, 수의사가 아님”
   - 프롬프트: “아래 facts만 근거로 답하고, 없는 숫자는 만들지 마”
   - facts: 방금 조회한 JSON (예: 이번 주 3회 8.2km, 치즈=금지)
   - 히스토리: 이 세션의 이전 대화 (맥락 유지)

6. **LLM → 문장**  
   예: “이번 주는 3번, 8.2km라 조금 적은 편이에요. 치즈는 알레르기 때문에 주지 마세요.”  
   `stub`이면 키 없이 facts를 문장으로 요약하고, 나중에 키를 넣으면 같은 입력을 실제 모델에 보냅니다.

7. **가드레일 (저장 전)**  
   음식이 `금지`인데 모델이 “괜찮아요”라고 하면 서버가 그 문장을 막고 금지 안내로 바꿉니다. 답변 끝에 면책(“참고용이며 진료가 아닙니다”)을 붙입니다.

8. **저장 후 화면**  
   유저 질문과 봇 답을 `chat_message`에 남기고, 화면에 봇 답을 보여 줍니다. 다음 질문 때 이 히스토리를 다시 넣습니다.

### LLM이 도구를 고르지 않는 이유

GPT/Claude 같은 모델은 “function calling”으로 스스로 DB를 조회할 수도 있습니다. 지금은 유료/무료·벤더가 미정이라 그 기능에 의존하지 않습니다.

대신 **서버가 항상 facts를 먼저 채웁니다.** 모델은 문장 생성기만 합니다. 나중에 벤더를 정하면 같은 `ChatTools`를 function calling에 연결하면 되고, 조회 로직은 다시 짤 필요가 없습니다.

### 채팅이라고 소켓(WebSocket)이 필요한가

**MVP에서는 필요 없습니다.** 채팅창 UI와 소켓 통신은 다른 문제입니다.

이 봇은 카카오톡처럼 상대가 아무 때나 메시지를 밀어 넣는 구조가 아닙니다. 유저가 질문하면 서버가 답을 **한 번에** 돌려주는 Q&A입니다. 그래서 지금 쓰는 것과 같은 HTTP면 됩니다.

```
유저가 전송
  → POST /api/chats/sessions/{id}/messages
  → 서버가 DB 조회 + LLM 호출 (수 초)
  → 완성된 답변 JSON으로 응답
  → 화면에 말풍선 추가
```

연결을 계속 열어 둘 이유가 없습니다. 기존 Axios 패턴을 그대로 쓰고, LLM 대기만 길 수 있어서 채팅 POST 타임아웃만 60초로 늘리면 됩니다.

소켓이 필요해지는 경우는 대략 이런 때입니다.

| 하고 싶은 것 | 통신 |
|---|---|
| 질문 → 답 한 덩어리 (지금 MVP) | HTTP POST면 충분 |
| 글자가 한 글자씩 나오기 (타이핑 효과) | SSE 또는 스트리밍 HTTP. 소켓이 필수는 아님 |
| 여러 사람이 같은 방에 실시간으로 주고받기 | WebSocket이 맞음 |
| 서버가 먼저 “산책 부족해요”를 푸시 | 소켓 또는 푸시. 이번 범위 아님 |

사람 대 사람 메신저가 아니라 **한 명이 봇에게 물어보는** 형태라서, 소켓을 넣으면 구현·배포·재연결만 커지고 건강 조회 로직에는 도움이 되지 않습니다.

### 이 구조에서 일부러 안 넣는 것

- **RAG**: 문서(PDF)를 벡터 검색하는 방식. 산책 km는 문서가 아니라 테이블 행입니다.
- **NER / Query Refinement**: 검색어를 다듬는 뉴먼 파이프라인. 펫은 화면에서 이미 고릅니다.
- **스트리밍 / WebSocket**: 답변을 한 번에 받는 HTTP POST. 실시간 양방향 연결은 쓰지 않습니다.

## 범위

**포함**

- 채팅 UI, 세션/메시지 저장, LLM 추상화, 페르소나/프롬프트/가드레일
- 도구: 프로필, 산책 합계, 음식 안전
- LLM `provider`를 yml로 전환 (`stub` 기본, openai/anthropic/gemini 자리만)

**제외**

- RAG, NER, 교정, Query Refinement, 프롬프트 빌드, 스트리밍/SSE, WebSocket
- 품종/종/신장 컬럼 추가, 수의사 진단, JWT 도입
- 뉴먼 백오피스 연동

## 백엔드 (`service-kyungmin-backend`)

기존 관례: 패키지 `domain/{name}`, API는 `/api/...` (v1 없음), 유저는 요청의 `userId`. JWT 없음.

### 도메인

새 패키지 `domain/chat`:

- `ChatSession`: `userId`, `petId`, `createdAt`, `updatedAt` (Integer PK)
- `ChatMessage`: `sessionId`, `role` (`user`/`assistant`), `content`, `createdAt`

대화 전체를 세션 테이블의 **한 컬럼에 이어 붙이지 않습니다.** 방이 하나(`chat_session`)이고, 말풍선마다 행이 하나씩(`chat_message`)입니다.

예시: 초코 세션에서 두 턴을 주고받으면 행은 이렇게 늘어납니다.

| chat_message.id | session_id | role | content | created_at |
|---|---|---|---|---|
| 1 | 10 | user | 이번 주 운동량 어때? | 21:00 |
| 2 | 10 | assistant | 이번 주는 3번, 8.2km예요. ... | 21:00 |
| 3 | 10 | user | 치즈 줘도 돼? | 21:01 |
| 4 | 10 | assistant | 알레르기 때문에 주지 마세요. ... | 21:01 |

`content`에는 **그 말풍선 한 개**만 들어갑니다. 대화가 길어져도 컬럼 값이 커지는 게 아니라 행이 늘어납니다. 불러올 때는 `WHERE session_id = 10 ORDER BY created_at`으로 여러 줄을 읽습니다.

한 말풍선이 길어도 Postgres `text`는 수 GB까지 가능해서, LLM 답변 몇 천 자면 문제가 되지 않습니다. 모델에 넣을 때도 전체 이력을 다 넣지 않고 **최근 N개**(예: 20턴)만 잘라 씁니다.

펫이 해당 유저 것인지 [`UserPetRepository.findByIdAndDeletedAtIsNull`](service-kyungmin-backend/src/main/java/com/kyungmin/backend/service_kyungmin_backend/domain/pet/repository/UserPetRepository.java)로 검증합니다.

대화 저장은 **MongoDB가 아니라 PostgreSQL**을 씁니다. 뉴먼(백오피스)에서 대화·LLM 설정을 Mongo에 둔 것과 **같은 이유가 여기에는 없습니다.**

뉴먼은 챗봇 **플랫폼**입니다. 프로젝트 하나에 페르소나, LLM, 가드레일, 교정, NER, RAG, 추론 설정이 중첩 JSON으로 들어가고, 기능 플래그가 자주 늘었습니다. 테이블을 쪼개면 컬럼이 끝없이 늘어나서, 문서 하나(`KnewmanProject` 형태)로 두는 편이 맞았습니다. 대화도 그 파이프라인 로그(검색 결과, 중간 단계)를 같이 넣기 쉬워 Mongo에 붙인 경우가 많습니다. 그리고 뉴먼 쪽 주 저장소가 이미 Mongo면, 대화만 Postgres로 빼는 게 더 이상합니다.

경민 건강 봇은 반대입니다.

- LLM 설정은 프로젝트 JSON이 아니라 `application.yml`의 `provider` / `model` / `api-key` 정도
- 대화 행은 `role` + `content` + 시각으로 고정
- 세션은 반드시 `user` / `user_pet`에 묶이고, 답의 근거는 같은 Postgres의 산책·알레르기 테이블

여기서 Mongo를 쓰면 “설정이 유연해서”가 아니라, **이미 있는 펫·산책 DB 옆에 대화 전용 DB를 하나 더 두는 것**입니다. 펫 소유 확인은 Postgres, 메시지는 Mongo가 되어 뉴먼 때와 달리 이득이 없습니다.

Mongo가 채팅에 항상 더 나은 것도 아닙니다. 예전에 대화 전체를 문서 하나 안에 배열로 넣었다면, 길어질수록 그 문서가 커집니다. 지금 설계는 말풍선마다 행이라 그 문제가 없습니다.

### API

[`UserPetController`](service-kyungmin-backend/src/main/java/com/kyungmin/backend/service_kyungmin_backend/domain/pet/controller/UserPetController.java)와 같은 스타일.

- `POST /api/chats/sessions` — `{ userId, petId }`
- `GET /api/chats/sessions?userId=` — 목록
- `GET /api/chats/sessions/{id}/messages`
- `POST /api/chats/sessions/{id}/messages` — `{ userId, content }` → assistant 답변

### 도구 (Java)

기존 서비스 위를 얇게 감쌉니다.

| 도구 | 구현 |
|---|---|
| 프로필 | 이름, 생일, 몸무게, 알레르기 ([`UserPet`](service-kyungmin-backend/src/main/java/com/kyungmin/backend/service_kyungmin_backend/domain/pet/entity/UserPet.java)) |
| 산책 합계 | 기간 내 횟수, 총 거리, 총 시간, 평균 속력. [`UserPetWalkRepository`](service-kyungmin-backend/src/main/java/com/kyungmin/backend/service_kyungmin_backend/domain/pet/repository/UserPetWalkRepository.java)에 `findByPetIdAndWalkDateBetween` 추가 (지금은 `findByPetId`만 있음) |
| 음식 안전 | `petAllergy` 부분 일치 + `classpath:chat/forbidden-foods.json` (초콜릿, 포도, 양파, 자일리톨 등) → `금지` / `주의` / `정보없음` |

매 턴 오케스트레이터:

1. 선택 펫 프로필 + 최근 7일 산책 합계는 **항상** facts에 넣음
2. 음식·간식 뉘앙스면 `check_food_safety` 추가
3. 모델에는 facts JSON만 주고, 없는 숫자는 만들지 말라고 지시

### 정책 레이어

코드 상수 또는 `chat/system-prompt.txt` 한 파일.

- 페르소나: 반려동물 건강 도우미, 수의사가 아님
- 프롬프트: facts만 근거, 모르면 모른다, 정보없음 음식은 “괜찮다”고 하지 않음
- 가드레일: 진단/처방 금지, 응급은 병원, 답변 말미 면책 한 줄. 음식이 `금지`인데 모델이 허용하면 서버가 문구를 덮어씀

### LLM 추상화

[`build.gradle`](service-kyungmin-backend/build.gradle)에 HTTP 클라이언트/SDK가 없습니다. `LlmClient` 인터페이스만 두고 구현을 갈아끼웁니다.

```yaml
# application.yml
llm:
  provider: stub   # stub | openai | anthropic | gemini
  model: ""
  api-key: ""
```

- `stub`: 키 없이 facts를 문장으로 요약 (로컬 개발)
- 나머지: `WebClient` 또는 공식 SDK, 구현체는 빈 껍데기 + 주석/설정 자리. 키를 넣으면 바로 붙일 수 있게

채팅 API는 응답이 길 수 있으므로 해당 경로만 타임아웃을 여유 있게 (컨트롤러/WebClient 60초). 프론트 Axios 기본 10초는 채팅 호출만 늘립니다.

## 프론트 (`service-kyungmin-frontend/app`)

- [`routes.tsx`](service-kyungmin-frontend/app/src/routes.tsx)의 `/ai`에 `requireAuthForHome` 추가 (건강 데이터)
- [`AIScreen.tsx`](service-kyungmin-frontend/app/src/screens/AIScreen.tsx)를 채팅으로 교체: 상단 펫 선택(`getUserPets` + `getCurrentUserId()`), 메시지 목록, 입력/전송, 로딩. 스트리밍 없음
- Home의 `currentPetIndex`는 전역이 아니므로 AI에서 펫을 다시 고름
- [`petServices.ts`](service-kyungmin-frontend/app/src/services/petServices.ts) 패턴으로 `aiServices.ts` + [`src/types/ai.ts`](service-kyungmin-frontend/app/src/types)
- 스타일은 [`AIScreen.styles.ts`](service-kyungmin-frontend/app/src/styles/screens/AIScreen.styles.ts) 확장
- 채팅 POST만 `timeout: 60000`

## 구현 순서

1. 엔티티/API 뼈대 + stub LLM (연결만)
2. 프로필·산책 도구 + 주간 합계 쿼리
3. 음식 목록 + 가드레일 덮어쓰기
4. AI 화면 채팅 + 펫 선택
5. `LlmClient`에 실제 제공자 슬롯 (키는 나중에)
