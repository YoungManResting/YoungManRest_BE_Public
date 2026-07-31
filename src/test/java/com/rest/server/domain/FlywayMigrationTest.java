package com.rest.server.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.rest.server.global.support.DataJpaSupport;

class FlywayMigrationTest extends DataJpaSupport {

    @Autowired
    Flyway flyway;

    @Test
    void appliesAllMigrations() {
        assertThat(flyway.info().current()).isNotNull();
        assertThat(flyway.info().pending()).isEmpty();
    }
}
