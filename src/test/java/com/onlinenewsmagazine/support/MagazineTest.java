package com.onlinenewsmagazine.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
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
import org.springframework.core.annotation.Order;
import org.springframework.test.context.ActiveProfiles;

/** Runs the whole magazine and meets it over HTTP, the way a person does (system-design.md §6). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(MagazineTest.FakedTime.class)
public abstract class MagazineTest {

    protected static final String GOOD_PASSWORD = "Morning-Paper-1";

    private static final String SYSTEM_ADMINISTRATOR = "system-administrator@example.com";

    @LocalServerPort
    private int port;

    @Autowired
    protected AdjustableClock clock;

    @Autowired
    protected ReceivedEvents receivedEvents;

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

    /** The environment's one System Administrator, seeded by the first test that needs one. */
    protected Browser systemAdministrator() {
        Browser administrator = newBrowser();
        if (signIn(administrator, SYSTEM_ADMINISTRATOR, GOOD_PASSWORD).status() != 201) {
            Seeder.run(SYSTEM_ADMINISTRATOR, GOOD_PASSWORD);
            signIn(administrator, SYSTEM_ADMINISTRATOR, GOOD_PASSWORD);
        }
        return administrator;
    }

    protected static Answer createStaff(Browser administrator, String email, String... roles) {
        return administrator.post(
                "/v1/accounts/staff", Map.of("email", email, "password", GOOD_PASSWORD, "roles", List.of(roles)));
    }

    /** A new staff member, created by the System Administrator and signed in. */
    protected Browser staffMember(String... roles) {
        String email = newEmail();
        createStaff(systemAdministrator(), email, roles);
        return signedIn(email);
    }

    /** A signed-in person who holds this one role: Readers sign up themselves, the others are created. */
    protected Browser personWith(String role) {
        return role.equals("READER") ? signedInReader() : staffMember(role);
    }

    protected Browser signedInReader() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);
        return signedIn(email);
    }

    protected Browser signedIn(String email) {
        Browser person = newBrowser();
        assertThat(signIn(person, email, GOOD_PASSWORD).status()).isEqualTo(201);
        return person;
    }

    /** How an Administrator looks a person up. */
    protected static Answer find(Browser administrator, String email) {
        return administrator.get("/v1/accounts?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8));
    }

    protected static Answer block(Browser administrator, String email, String reason) {
        String accountId = find(administrator, email).text("accountId");
        return administrator.post("/v1/accounts/" + accountId + "/blocks", Map.of("reason", reason));
    }

    /** Waits for the daily task, which runs every second in tests, to delete a blocked account. */
    protected void awaitDeleted(String email) {
        await().atMost(Duration.ofSeconds(10))
                .until(() -> signIn(newBrowser(), email, GOOD_PASSWORD).status() == 401);
    }

    protected static Answer me(Browser person) {
        return person.get("/v1/accounts/me");
    }

    @TestConfiguration
    static class FakedTime {

        @Bean
        @Primary
        AdjustableClock adjustableClock() {
            return new AdjustableClock();
        }

        @Bean
        @Order(1)
        ReceivedEvents.BrokenReceiver brokenReceiver() {
            return new ReceivedEvents.BrokenReceiver();
        }

        @Bean
        @Order(2)
        ReceivedEvents receivedEvents() {
            return new ReceivedEvents();
        }
    }
}
