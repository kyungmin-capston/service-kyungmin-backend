package com.kyungmin.backend.service_kyungmin_backend.domain.category.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@Entity
@Table(name = "category")
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "\"name\"", length = 20, nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "community_id")
    private Community community;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    @PrePersist
    protected void onCreate() {
        this.createdAt = DateTimeConverter.now();
    }
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = DateTimeConverter.now();
    }
    @PreRemove
    public void onDelete() {
        this.deletedAt = DateTimeConverter.now();
    }
}

