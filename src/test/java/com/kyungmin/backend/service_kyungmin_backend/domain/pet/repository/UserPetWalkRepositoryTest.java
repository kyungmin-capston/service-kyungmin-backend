package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

/** QueryDSL로 작성한 산책 조회가 조건, 정렬, 펫 fetch join을 지키는지 H2에서 검증한다. */
@DataJpaTest
class UserPetWalkRepositoryTest {

    private static final LocalDate WALK_DATE = LocalDate.of(2026, 10, 14);

    @Autowired
    private UserPetWalkRepository walkRepository;
    @Autowired
    private TestEntityManager entityManager;

    private UserPet pet;
    private UserPet otherPet;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUserName("tester");
        user.setUserPassword("password");
        user.setUserNickname("tester");
        user.setUserPermission("USER");
        entityManager.persist(user);

        pet = pet(user, "dog");
        otherPet = pet(user, "other");
    }

    @Test
    @DisplayName("산책 ID로 조회하면 펫 정보를 함께 로딩한다")
    void findsReportSourceWithPetFetchJoined() {
        UserPetWalk walk = walk(pet, WALK_DATE, 10);
        entityManager.flush();
        entityManager.clear();

        Optional<UserPetWalk> result = walkRepository.findReportSourceById(walk.getId());

        assertThat(result).isPresent();
        assertThat(Hibernate.isInitialized(result.get().getPet())).isTrue();
        assertThat(result.get().getPet().getPetName()).isEqualTo("dog");
    }

    @Test
    @DisplayName("없는 산책 ID로 조회하면 빈 Optional을 반환한다")
    void returnsEmptyWhenReportSourceDoesNotExist() {
        assertThat(walkRepository.findReportSourceById(404)).isEmpty();
    }

    @Test
    @DisplayName("하루 산책은 해당 펫과 날짜만 시작 시각순으로 펫 정보와 함께 조회한다")
    void findsWalksOfPetAndDateOrderedByStartAt() {
        UserPetWalk evening = walk(pet, WALK_DATE, 18);
        UserPetWalk morning = walk(pet, WALK_DATE, 8);
        walk(pet, WALK_DATE.plusDays(1), 9);
        walk(otherPet, WALK_DATE, 7);
        entityManager.flush();
        entityManager.clear();

        List<UserPetWalk> result = walkRepository.findByPetIdAndWalkDateOrderByStartAtAsc(pet.getId(), WALK_DATE);

        assertThat(result).extracting(UserPetWalk::getId)
                .containsExactly(morning.getId(), evening.getId());
        assertThat(result).allSatisfy(walk -> assertThat(Hibernate.isInitialized(walk.getPet())).isTrue());
    }

    private UserPet pet(User user, String petName) {
        UserPet userPet = new UserPet();
        userPet.setUser(user);
        userPet.setPetName(petName);
        return entityManager.persist(userPet);
    }

    private UserPetWalk walk(UserPet userPet, LocalDate walkDate, int startHour) {
        UserPetWalk walk = new UserPetWalk();
        walk.setPet(userPet);
        walk.setDistance(1_000);
        walk.setAverageSpeed(4);
        walk.setWalkDate(walkDate);
        walk.setStartAt(walkDate.atTime(startHour, 0));
        walk.setEndAt(walkDate.atTime(startHour, 30));
        return entityManager.persist(walk);
    }
}
