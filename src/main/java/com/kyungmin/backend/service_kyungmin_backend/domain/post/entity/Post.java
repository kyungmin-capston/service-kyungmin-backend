package com.kyungmin.backend.service_kyungmin_backend.domain.post.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@Entity
@Table(name = "post")
@NoArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "community_id", nullable = false)
    private Community community;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, columnDefinition = "text")
    private String title;

    @Column(name = "\"content\"", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "image", columnDefinition = "text")
    private String image;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount;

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
    //게시글 수정 시 updatedAt 필드 업데이트
    public void onUpdate() {
        this.updatedAt = DateTimeConverter.now();
    }
    // 게시글 조회수 증가 메서드
    public void increaseViewCount() {
        this.viewCount++;
    }
    // 게시글 삭제 메서드 (soft delete)
    public void onDelete() {
        this.deletedAt = DateTimeConverter.now();
    }
}

