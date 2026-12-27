package com.onlinenewsmagazine.support;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;

/** Runs the whole magazine and meets it over HTTP, the way a person does (system-design.md §6). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(MagazineTest.FakedTime.class)
public abstract class MagazineTest {

    protected static final String GOOD_PASSWORD = "Morning-Paper-1";

    @LocalServerPort
    private int port;

    @Autowired
    protected AdjustableClock clock;

    @BeforeEach
    void startAtRealTime() {
        clock.followRealTime();
    }

    protected Browser newBrowser() {
        return new Browser("http://localhost:" + port);
    }

    /** Every test uses its own people, so tests can run in any order on one database. */
    protected static String newEmail() {
        return "person-" + UUID.randomUUID() + "@example.com";
    }

    protected static Map<String, Object> credentials(String email, String password) {
        return Map.of("email", email, "password", password);
    }

    protected static Answer signUp(Browser browser, String email, String password) {
        return browser.post("/v1/accounts", credentials(email, password));
    }

    protected static Answer signIn(Browser browser, String email, String password) {
        return browser.post("/v1/accounts/sessions", credentials(email, password));
    }

    @TestConfiguration
    static class FakedTime {

        @Bean
        @Primary
        AdjustableClock adjustableClock() {
            return new AdjustableClock();
        }
    }
}
