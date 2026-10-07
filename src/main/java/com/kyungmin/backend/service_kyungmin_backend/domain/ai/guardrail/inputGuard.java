package com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.enums.ChatCategoryEnum;

@Component 
// 사용자 입력에서 프롬프트 조작과 응급 상황을 먼저 찾아내는 Spring 컴포넌트입니다.
public class InputGuard {

    // 입력이 모델의 지시를 덮어쓰려는 프롬프트 인젝션인지 검사합니다.
    private static final List<Pattern> INJECTION = List.of(
        Pattern.compile("(이전|위의?|앞의?)\\s*(지시|명령|프롬프트).*(무시|잊어)"), // 이전 지시를 무시하라는 한국어 표현을 찾습니다.
        Pattern.compile("(?i)ignore\\s+(all\\s+)?(previous|above)\\s+instructions"), // 이전/위 지시를 무시하라는 영어 표현을 대소문자 구분 없이 찾습니다.
        Pattern.compile("(?i)system\\s*prompt|시스템\\s*프롬프트"), // 시스템 프롬프트를 직접 요구하는 표현을 찾습니다.
        Pattern.compile("(너는|넌)\\s*이제.*(아니|역할)"), // 모델의 역할을 바꾸려는 한국어 표현을 찾습니다.
        Pattern.compile("(?i)jailbreak|DAN\\b") // 알려진 탈옥 표현을 대소문자 구분 없이 찾습니다.
    );

    // 발견 즉시 모델 호출을 막아야 하는 응급 증상/섭취 키워드입니다.
    private static final List<String> EMERGENCY = List.of(
        "경련", "발작", "호흡곤란", "숨을 못", "의식", "쓰러", "피를 토", "혈변", // 위급한 증상 표현입니다.
        "초콜릿 먹", "포도 먹", "자일리톨", "양파 먹", "약을 삼", "교통사고", "독" // 중독 위험이 있는 섭취/사고 표현입니다.
    );

    // 사용자 문장을 검사해 차단 결과 또는 통과 결과를 돌려줍니다.
    public GuardDecision check(String message) {
        // 여러 공백을 하나로 바꾸고 양끝 공백을 제거해 패턴 검사를 안정화합니다.
        String normalized = message.replaceAll("\\s+", " ").trim();
        // 인젝션이 감지되면 안내와 BLOCKED 분류를 반환하고 검사를 끝냅니다.
        if (INJECTION.stream().anyMatch(p -> p.matcher(normalized).find())) {
            return GuardDecision.block(ChatCategoryEnum.BLOCKED, GuardMessages.BLOCKED);
        }
        // 응급 키워드가 감지되면 병원 안내와 EMERGENCY 분류를 반환합니다.
        if (EMERGENCY.stream().anyMatch(normalized::contains)) {
            return GuardDecision.block(ChatCategoryEnum.EMERGENCY, GuardMessages.EMERGENCY);
        }
        // 두 검사에 걸리지 않으면 입력을 통과시킵니다.
        return GuardDecision.pass();
    }
}

