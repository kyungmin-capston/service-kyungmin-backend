package com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_pet_walk")
@NoArgsConstructor
public class UserPetWalk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private UserPet pet;

    @Column(name = "distance", nullable = false)
    private Integer distance;

    @Column(name = "average_speed", nullable = false)
    private Integer averageSpeed;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "date", nullable = false)
    private LocalDate walkDate;

    @OneToMany(mappedBy = "userPetWalk", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PetWalkPoint> points = new ArrayList<>();

    public void addPoint(PetWalkPoint point) {
        point.setUserPetWalk(this);
        this.points.add(point);
    }
}

