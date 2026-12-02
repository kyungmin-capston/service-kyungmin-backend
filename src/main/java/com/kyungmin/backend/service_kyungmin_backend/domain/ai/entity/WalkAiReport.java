package com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "walk_ai_report")
@NoArgsConstructor
// 산책 기록 한 건에 생성된 AI 또는 RULE 리포트를 하나만 보관합니다.
public class WalkAiReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // unique 외래 키로 산책별 리포트의 1:1 관계를 DB에서도 보장합니다.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "walk_id", nullable = false, unique = true)
    private UserPetWalk walk;

    @Column(name = "headline", length = 50, nullable = false)
    private String headline;

    @Column(name = "summary", columnDefinition = "text", nullable = false)
    private String summary;

    // DB에는 |로 이어 저장하고 응답 변환 시 다시 List<String>으로 나눕니다.
    @Column(name = "tips", columnDefinition = "text")
    private String tips;

    @Column(name = "level", length = 10, nullable = false)
    private String level;

    // AI는 모델 생성 결과, RULE은 장애 시 템플릿 결과를 의미합니다.
    @Column(name = "source", length = 10, nullable = false)
    private String source;

    // RULE에는 모델이 쓰이지 않으므로 null일 수 있습니다.
    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 생성 시각은 RULE 재시도 제한에도 사용되므로 값이 지정되지 않았을 때만 기본값을 둡니다.
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = DateTimeConverter.now();
        }
    }
}