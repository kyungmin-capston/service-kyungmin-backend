package com.kyungmin.backend.service_kyungmin_backend.domain.ai.guardrail;

public final class GuardMessages {

    // 건강과 무관한 질문을 건강 상담으로 되돌리는 안내입니다.
    public static final String OFF_TOPIC =
	    "저는 반려동물 건강 관련 질문만 도와드릴 수 있어요. 식이, 알러지, 체중, 운동, 증상 등에 대해 물어봐 주세요.";
    // 프롬프트 조작 등 정책 위반 입력을 거절할 때 표시합니다.
    public static final String BLOCKED =
	    "해당 요청은 처리할 수 없어요. 반려동물 건강에 관한 질문을 입력해 주세요.";
    // 응급 키워드가 감지되면 모델 답변 대신 즉시 병원 연락을 안내합니다.
    public static final String EMERGENCY =
	    "응급 상황일 수 있어요. 지금 바로 가까운 동물병원이나 24시 동물응급센터에 연락해 주세요. "
		    + "먹은 물건·양·시간을 메모해 가면 진료에 도움이 됩니다.";
    // AI 답변 끝에 붙여 수의사 진료를 대체하지 않음을 알립니다.
    public static final String DISCLAIMER =
	    "※ 참고용 정보이며 수의사의 진료를 대신하지 않습니다.";
    // 모델 또는 외부 서비스 오류가 발생했을 때 표시합니다.
    public static final String ERROR =
	    "지금은 답변을 만들 수 없어요. 잠시 후 다시 시도해 주세요.";

    // 상수만 제공하고 객체 생성은 허용하지 않습니다.
    private GuardMessages() {
    }
}
