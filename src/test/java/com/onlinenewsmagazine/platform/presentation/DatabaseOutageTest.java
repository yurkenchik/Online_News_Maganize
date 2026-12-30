package com.onlinenewsmagazine.platform.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

/**
 * ARCHITECTURE.md §4: while the database can't be reached, requests get 503, never the content. The property gives
 * this test a server of its own, because it cuts that server off from its database.
 */
@TestPropertySource(properties = "spring.application.name=magazine-without-a-database")
@DirtiesContext
class DatabaseOutageTest extends MagazineTest {

    @Autowired
    private HikariDataSource hikariDataSource;

    @Test
    void requests_are_told_to_come_back_later() {
        Browser reader = signedInReader();
        hikariDataSource.close();

        assertUnavailable(me(reader));
        assertUnavailable(signUp(newBrowser(), newEmail(), GOOD_PASSWORD));
    }

    private static void assertUnavailable(Answer answer) {
        assertThat(answer.status()).isEqualTo(503);
        assertThat(answer.text("code")).isEqualTo("platform.unavailable");
        assertThat(answer.body().path("retryable").asBoolean()).isTrue();
    }
}
