package com.rest.server.domain.user.repository;

import static org.assertj.core.api.Assertions.assertThat;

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
}
