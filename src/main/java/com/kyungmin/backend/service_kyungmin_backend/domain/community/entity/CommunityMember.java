package com.kyungmin.backend.service_kyungmin_backend.domain.community.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@Entity
@Table(name = "community_has_user")
@NoArgsConstructor
public class CommunityMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "community_id", nullable = false)
    private Community community;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "\"rank\"", length = 10, nullable = false)
    private MemberRankEnum rank;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private MemberStatusEnum status;
    //가입신청시간
    @Column(name = "applied_at")
    private LocalDateTime appliedAt;
    //가입승인시간
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    //탈퇴시간
    @Column(name = "left_at")
    private LocalDateTime leftAt;

    public void leave(){
        this.status = MemberStatusEnum.LEFT;
        this.leftAt = DateTimeConverter.now();
    }
    public void approve(){
        this.status = MemberStatusEnum.APPROVED;
        this.approvedAt = DateTimeConverter.now();
    }
    public void reject(){
        this.status = MemberStatusEnum.REJECTED;
    }
    public void kick(){
        this.status = MemberStatusEnum.KICKED;
        this.leftAt =DateTimeConverter.now();
    }
}

