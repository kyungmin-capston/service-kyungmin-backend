package com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
@Table(name = "user_pet")
@NoArgsConstructor
public class UserPet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "pet_name", length = 10, nullable = false)
    private String petName;

    @Column(name = "pet_birth")
    private LocalDate petBirth;

    @Column(name = "pet_weight")
    private Integer petWeight;

    @Column(name = "pet_breed", length = 80)
    private String petBreed;

    @Column(name = "pet_image", columnDefinition = "text")
    private String petImage;

    @Convert(converter = ImageCrop.JsonConverter.class)
    @Column(name = "pet_image_crop", columnDefinition = "text")
    private ImageCrop petImageCrop;

    @Column(name = "pet_allergy", columnDefinition = "text")
    private String petAllergy;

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
