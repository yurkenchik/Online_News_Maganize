package com.onlinenewsmagazine.accounts.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.support.MagazineTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;

/** A use case succeeds or fails as a whole: @InOneTransaction does nothing unless platform's wiring honours it. */
class InOneTransactionTest extends MagazineTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void a_use_case_that_fails_halfway_leaves_nothing_behind() {
        String email = newEmail();

        // The account is already written when its event can't be raised.
        assertThat(signUp(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(500);

        assertThat(jdbcClient
                        .sql("SELECT count(*) FROM accounts.account WHERE email = :email")
                        .param("email", email)
                        .query(Integer.class)
                        .single())
                .isZero();
    }

    @TestConfiguration
    static class EventsThatCanNotBeRaised {

        @Bean
        @Primary
        AccountEvents brokenAccountEvents() {
            return event -> {
                throw new IllegalStateException("The event can't be raised");
            };
        }
    }
}
