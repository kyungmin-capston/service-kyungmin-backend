package com.kyungmin.backend.service_kyungmin_backend.domain.community.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDateTime;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.Region;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.entity.RegionDetail;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;
import com.kyungmin.backend.service_kyungmin_backend.domain.image.ImageCrop;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@Entity
@Table(name = "community")
@NoArgsConstructor
public class Community {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "community_name", nullable = false, columnDefinition = "text")
    private String communityName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_region_id")
    private Region region;

    @ManyToOne
    @JoinColumn(name = "community_region_detail_id")
    private RegionDetail regionDetail;

    @Column(name = "simple_introduce", length = 50, nullable = false)
    private String simpleIntroduce;

    @Column(name = "introduce", nullable = false, columnDefinition = "text")
    private String introduce;

    @Column(name = "imgURL")
    private String imgURL;

    @Convert(converter = ImageCrop.JsonConverter.class)
    @Column(name = "image_crop", columnDefinition = "text")
    private ImageCrop imageCrop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_creator_id")
    private User creator;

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
}
