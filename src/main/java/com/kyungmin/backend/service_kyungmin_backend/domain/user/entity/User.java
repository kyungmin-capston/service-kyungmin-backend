package com.kyungmin.backend.service_kyungmin_backend.domain.user.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "\"user\"")
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_name", nullable = false, columnDefinition = "text")
    private String userName;

    @Column(name = "user_password", nullable = false, columnDefinition = "text")
    private String userPassword;

    @Column(name = "user_nickname", nullable = false, columnDefinition = "text")
    private String userNickname;

    @Column(name = "profile_image", columnDefinition = "text")
    private String profileImage;

    @Column(name = "user_email", columnDefinition = "text")
    private String userEmail;

    @Column(name = "user_permission", nullable = false, columnDefinition = "text")
    private String userPermission;

    @Column(name = "region", length = 20)
    private String region;

    @Column(name = "region_detail", length = 20)
    private String regionDetail;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = DateTimeConverter.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = DateTimeConverter.now();
    }

    public void onDelete() {
        this.deletedAt = DateTimeConverter.now();
    }
}

