package com.rest.server.domain.user.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.support.DataJpaSupport;

class UserRepositoryTest extends DataJpaSupport {

    @Autowired
    private UserRepository userRepository;

    @Test
    void appliesDatabaseDefaultsWhenCreatingUser() {
        User user = userRepository.saveAndFlush(User.create("쉬는개발자"));

        assertThat(user.isAdmin()).isFalse();
        assertThat(user.isAdsEnabled()).isTrue();
    }

    @Test
    void recordsActivityOnlyWhenTheLastRecordIsStale() {
        User user = userRepository.saveAndFlush(User.create("쉬는개발자"));
        Instant now = Instant.now();

        int firstUpdated = userRepository.recordActivity(user.getId(), now, now.minus(Duration.ofMinutes(5)));
        int throttled = userRepository.recordActivity(
                user.getId(),
                now.plusSeconds(60),
                now.plusSeconds(60).minus(Duration.ofMinutes(5)));
        int afterInterval = userRepository.recordActivity(
                user.getId(),
                now.plus(Duration.ofMinutes(6)),
                now.plus(Duration.ofMinutes(6)).minus(Duration.ofMinutes(5)));

        assertThat(firstUpdated).isEqualTo(1);
        assertThat(throttled).isZero();
        assertThat(afterInterval).isEqualTo(1);
    }

    @Test
    void countsUsersByCreationAndActivityBoundary() {
        User active = userRepository.saveAndFlush(User.create("활동한사용자"));
        userRepository.saveAndFlush(User.create("조용한사용자"));
        Instant now = Instant.now();
        userRepository.recordActivity(active.getId(), now, now.minus(Duration.ofMinutes(5)));
        em.flush();
        em.clear();

        Instant boundary = now.minus(Duration.ofMinutes(1));

        assertThat(userRepository.countByDeletedAtIsNull()).isEqualTo(2);
        assertThat(userRepository.countByDeletedAtIsNullAndCreatedAtGreaterThanEqual(boundary)).isEqualTo(2);
        assertThat(userRepository.countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(boundary)).isEqualTo(1);
        assertThat(userRepository.countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(now.plusSeconds(1))).isZero();
    }
}
