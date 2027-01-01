package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** ACC-FR-01: every change to an account is recorded with who did it, when and why. */
class ACCFR01HistoryTest extends MagazineTest {

    private static final Instant NOW = Instant.parse("2027-02-10T10:00:00Z");
    private static final String REASON = "Insulted other readers";

    @Autowired
    private JdbcClient jdbcClient;

    // ACC-FR-01-INT-TST-01
    @Test
    void what_people_do_to_their_own_account_is_recorded_under_their_own_id() {
        clock.setTo(NOW);
        Browser reader = signedInReader();
        String id = me(reader).text("accountId");
        reader.put("/v1/accounts/me/password", Map.of("newPassword", "Evening-Paper-2"));
        reader.delete("/v1/accounts/me");

        assertThat(historyOf(id))
                .containsExactly(
                        new Entry("OPENED", id, NOW, null, null, "ACTIVE", "READER"),
                        new Entry("PASSWORD_CHANGED", id, NOW, null, "ACTIVE", "ACTIVE", "READER"),
                        new Entry("DELETED", id, NOW, null, "ACTIVE", "DELETED", "READER"));
    }

    // ACC-FR-01-INT-TST-01
    @Test
    void what_an_administrator_does_is_recorded_under_the_administrators_id() {
        clock.setTo(NOW);
        Browser administrator = systemAdministrator();
        String administratorId = me(administrator).text("accountId");
        String email = newEmail();
        String id = createStaff(administrator, email, "AUTHOR").text("accountId");
        signedIn(email).put("/v1/accounts/me/first-password-offer", Map.of("answer", "KEEP"));
        administrator.put("/v1/accounts/" + id + "/roles", Map.of("roles", List.of("AUTHOR", "EDITOR")));
        administrator.put("/v1/accounts/" + id + "/roles", Map.of("roles", List.of("EDITOR")));
        block(administrator, email, REASON);

        assertThat(historyOf(id))
                .containsExactly(
                        new Entry("OPENED", administratorId, NOW, null, null, "ACTIVE", "AUTHOR"),
                        new Entry("FIRST_PASSWORD_KEPT", id, NOW, null, "ACTIVE", "ACTIVE", "AUTHOR"),
                        new Entry("ROLES_CHANGED", administratorId, NOW, null, "ACTIVE", "ACTIVE", "AUTHOR,EDITOR"),
                        new Entry("ROLES_CHANGED", administratorId, NOW, null, "ACTIVE", "ACTIVE", "EDITOR"),
                        new Entry("BLOCKED", administratorId, NOW, REASON, "ACTIVE", "BLOCKED", "EDITOR"));
    }

    // ACC-FR-01-INT-TST-01
    @Test
    void a_refused_action_leaves_no_record() {
        Browser administrator = systemAdministrator();
        Browser reader = signedInReader();
        String id = me(reader).text("accountId");

        administrator.put("/v1/accounts/" + id + "/roles", Map.of("roles", List.of("EDITOR")));
        block(administrator, me(reader).text("email"), " ");
        reader.put("/v1/accounts/me/password", Map.of("newPassword", "short"));

        assertThat(historyOf(id)).extracting(Entry::action).containsExactly("OPENED");
    }

    // ACC-FR-01-INT-TST-01
    @Test
    void no_record_is_changed_or_removed() {
        UUID id = UUID.fromString(me(signedInReader()).text("accountId"));

        for (String attempt : List.of(
                "UPDATE accounts.account_history SET reason = 'other' WHERE account_id = :id",
                "DELETE FROM accounts.account_history WHERE account_id = :id")) {
            assertThatThrownBy(() -> jdbcClient.sql(attempt).param("id", id).update())
                    .isInstanceOf(DataAccessException.class);
        }
        assertThat(historyOf(id.toString())).hasSize(1);
    }

    // ACC-FR-01-INT-TST-02
    @Test
    void an_automatic_deletion_is_recorded_as_done_by_the_system() {
        clock.setTo(NOW);
        Browser reader = signedInReader();
        String id = me(reader).text("accountId");
        String email = me(reader).text("email");
        block(systemAdministrator(), email, REASON);
        Instant dueDay = Instant.parse("2027-05-10T00:00:00Z");
        clock.setTo(dueDay);
        awaitDeleted(email);

        assertThat(historyOf(id)).hasSize(3).last().satisfies(entry -> {
            assertThat(entry.action()).isEqualTo("DELETED");
            assertThat(entry.actorId()).as("the system, not a person").isNull();
            assertThat(entry.at()).isEqualTo(dueDay);
        });
    }

    // ACC-FR-01-INT-TST-03
    @Test
    void the_records_never_hold_an_email_a_password_or_its_hash() {
        Browser reader = signedInReader();
        String id = me(reader).text("accountId");
        String email = me(reader).text("email");
        reader.put("/v1/accounts/me/password", Map.of("newPassword", "Evening-Paper-2"));
        reader.delete("/v1/accounts/me");

        List<String> everything = jdbcClient
                .sql("SELECT h::text FROM accounts.account_history h WHERE account_id = :id")
                .param("id", UUID.fromString(id))
                .query(String.class)
                .list();

        assertThat(everything).hasSize(3).allSatisfy(record -> assertThat(record)
                .contains(id)
                .doesNotContain(email, GOOD_PASSWORD, "Evening-Paper-2", "argon2"));
    }

    private List<Entry> historyOf(String accountId) {
        return jdbcClient
                .sql("SELECT * FROM accounts.account_history WHERE account_id = :id ORDER BY id")
                .param("id", UUID.fromString(accountId))
                .query((row, number) -> new Entry(
                        row.getString("action"),
                        row.getString("actor_id"),
                        row.getTimestamp("at").toInstant(),
                        row.getString("reason"),
                        row.getString("status_before"),
                        row.getString("status_after"),
                        row.getString("roles")))
                .list();
    }

    private record Entry(
            String action,
            String actorId,
            Instant at,
            String reason,
            String statusBefore,
            String statusAfter,
            String roles) {}
}
