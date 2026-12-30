package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-10: a blocked account is deleted 3 months after the block; the block itself is NEWS-BR-11 and 23. */
class ACCBR10BlockedAccountTest extends MagazineTest {

    private static final String REASON = "Insulted other readers";

    // ACC-BR-10-E2E-TST-01, ACC-BR-10-E2E-TST-02
    @ParameterizedTest
    @CsvSource({
        "2027-01-10T15:00:00Z, 2027-01-09T15:00:00Z, 2027-04-09T23:59:00Z, 2027-04-10T00:00:00Z",
        "2027-11-30T15:00:00Z, 2027-11-28T15:00:00Z, 2028-02-28T23:59:00Z, 2028-02-29T00:00:00Z"
    })
    void the_account_is_deleted_on_its_due_day_and_not_a_day_earlier(
            Instant blockedAt, Instant earlierBlock, Instant dayBefore, Instant dueDay) {
        String earlier = blockedReader(earlierBlock);
        String email = blockedReader(blockedAt);

        clock.setTo(dayBefore);
        awaitDeleted(earlier);
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status())
                .as("still exists and is still blocked")
                .isEqualTo(403);

        clock.setTo(dueDay);
        awaitDeleted(email);
        assertThat(find(systemAdministrator(), email).status()).isEqualTo(404);
    }

    // ACC-BR-10-E2E-TST-03
    @Test
    void nobody_unblocks_an_account() {
        String email = blockedReader(clock.instant());
        Browser administrator = systemAdministrator();
        String accountId = find(administrator, email).text("accountId");

        assertThat(administrator.delete("/v1/accounts/" + accountId + "/blocks").status())
                .isGreaterThanOrEqualTo(400);
        assertThat(administrator
                        .put("/v1/accounts/" + accountId + "/roles", Map.of("roles", List.of("READER")))
                        .status())
                .isEqualTo(409);
        assertThat(block(administrator, email, "Another reason").status()).isEqualTo(409);

        Answer stillBlocked = signIn(newBrowser(), email, GOOD_PASSWORD);
        assertThat(stillBlocked.status()).isEqualTo(403);
        assertThat(stillBlocked.text("message")).isEqualTo(REASON);
    }

    // ACC-BR-10-E2E-TST-04
    @Test
    void after_the_deletion_the_email_opens_a_new_account_with_nothing_carried_over() {
        clock.setTo(Instant.parse("2027-06-01T10:00:00Z"));
        Browser administrator = systemAdministrator();
        String email = newEmail();
        String oldId = createStaff(administrator, email, "AUTHOR").text("accountId");
        block(administrator, email, REASON);
        clock.setTo(Instant.parse("2027-09-01T00:00:00Z"));
        awaitDeleted(email);

        Answer signedUp = signUp(newBrowser(), email, "Evening-Paper-2");

        assertThat(signedUp.status()).isEqualTo(201);
        assertThat(signedUp.text("accountId")).isNotEqualTo(oldId);
        assertThat(signedUp.texts("roles")).isEqualTo(List.of("READER"));
    }

    // NEWS-BR-11-E2E-TST-02, NEWS-BR-11-E2E-TST-04, NEWS-BR-23-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"READER", "AUTHOR", "EDITOR", "ADMINISTRATOR"})
    void a_blocked_person_of_any_role_gets_only_the_reason(String role) {
        Browser person = role.equals("READER") ? signedInReader() : staffMember(role);
        String email = me(person).text("email");

        assertThat(block(systemAdministrator(), email, REASON).status()).isEqualTo(204);

        for (Answer refused : List.of(
                me(person),
                person.put("/v1/accounts/me/password", Map.of("newPassword", "Evening-Paper-2")),
                signIn(newBrowser(), email, GOOD_PASSWORD))) {
            assertThat(refused.status()).isEqualTo(403);
            assertThat(refused.text("code")).isEqualTo("blocked");
            assertThat(refused.text("message")).isEqualTo(REASON);
        }
        assertThat(signIn(newBrowser(), email, "Wrong-Paper-9").status())
                .as("the reason is shown only to whoever knows the password")
                .isEqualTo(401);
    }

    // NEWS-BR-11-E2E-TST-06
    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void a_block_without_a_reason_is_refused(String reason) {
        Browser reader = signedInReader();

        Answer refused = block(systemAdministrator(), me(reader).text("email"), reason);

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.text("code")).isEqualTo("accounts.block-reason-missing");
        assertThat(me(reader).status()).isEqualTo(200);
    }

    // NEWS-BR-11-E2E-TST-03, NEWS-BR-23-E2E-TST-02, NEWS-BR-23-E2E-TST-03
    @Test
    void only_an_administrator_allowed_to_block_the_person_does_so() {
        Browser system = systemAdministrator();
        Browser human = staffMember("ADMINISTRATOR");
        Browser reader = signedInReader();
        Browser colleague = staffMember("ADMINISTRATOR");
        String readerId = me(reader).text("accountId");

        for (Browser notAllowed : List.of(staffMember("EDITOR"), staffMember("AUTHOR"), signedInReader())) {
            assertThat(blockById(notAllowed, readerId)).isEqualTo(403);
        }
        assertThat(blockById(newBrowser(), readerId)).isEqualTo(401);
        assertThat(blockById(human, me(colleague).text("accountId"))).isEqualTo(403);
        assertThat(blockById(human, me(system).text("accountId"))).isEqualTo(403);
        assertThat(blockById(system, me(system).text("accountId"))).isEqualTo(403);
        assertThat(me(reader).status()).isEqualTo(200);
        assertThat(blockById(human, readerId)).isEqualTo(204);
    }

    private String blockedReader(Instant at) {
        clock.setTo(at);
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);
        assertThat(block(systemAdministrator(), email, REASON).status()).isEqualTo(204);
        return email;
    }

    private static int blockById(Browser administrator, String accountId) {
        return administrator
                .post("/v1/accounts/" + accountId + "/blocks", Map.of("reason", REASON))
                .status();
    }

    private void awaitDeleted(String email) {
        await().atMost(Duration.ofSeconds(10))
                .until(() -> signIn(newBrowser(), email, GOOD_PASSWORD).status() == 401);
    }
}
