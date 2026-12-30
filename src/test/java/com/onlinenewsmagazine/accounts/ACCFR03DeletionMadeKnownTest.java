package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.accounts.application.published.AccountAnswer;
import com.onlinenewsmagazine.accounts.application.published.GetAccount;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import com.onlinenewsmagazine.support.ReceivedEvents;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

/** ACC-FR-03: other modules can tell that an account was deleted. */
class ACCFR03DeletionMadeKnownTest extends MagazineTest {

    @Autowired
    private ApplicationContext applicationContext;

    // ACC-FR-03-INT-TST-01
    @Test
    void a_deleted_account_is_answered_as_deleted_and_nothing_more() {
        Browser reader = signedInReader();
        AccountId accountId = idOf(reader);
        reader.delete("/v1/accounts/me");

        assertThat(ask(accountId)).isEqualTo(new AccountAnswer.Deleted(accountId));
    }

    // ACC-FR-03-INT-TST-01
    @Test
    void an_account_the_system_deleted_is_answered_as_deleted_too() {
        clock.setTo(Instant.parse("2027-02-10T10:00:00Z"));
        Browser reader = signedInReader();
        AccountId accountId = idOf(reader);
        String email = me(reader).text("email");
        block(systemAdministrator(), email, "Insulted other readers");
        assertThat(ask(accountId))
                .isEqualTo(new AccountAnswer.Existing(accountId, true, Set.of(Role.READER), Optional.empty()));

        clock.setTo(Instant.parse("2027-05-10T00:00:00Z"));
        awaitDeleted(email);

        assertThat(ask(accountId)).isEqualTo(new AccountAnswer.Deleted(accountId));
        assertThat(receivedEvents.awaitOf("accounts.deleted", accountId.value().toString()))
                .hasSize(1);
    }

    // ACC-FR-03-INT-TST-02
    @Test
    void an_unknown_id_is_told_apart_from_a_deleted_one() {
        AccountId neverExisted = new AccountId(UUID.randomUUID());

        assertThat(ask(neverExisted)).isEqualTo(new AccountAnswer.Unknown(neverExisted));
    }

    // ACC-FR-03-INT-TST-02
    @Test
    void an_existing_account_is_answered_with_its_roles_and_level() {
        AccountId administrator = idOf(staffMember("ADMINISTRATOR"));

        assertThat(ask(administrator))
                .isEqualTo(new AccountAnswer.Existing(
                        administrator, false, Set.of(Role.ADMINISTRATOR), Optional.of(AdministratorLevel.HUMAN)));
    }

    // ACC-FR-03-INT-TST-01
    @Test
    void a_deletion_is_announced_once_with_the_id_and_the_time_only() {
        Browser reader = signedInReader();
        String accountId = me(reader).text("accountId");

        reader.delete("/v1/accounts/me");

        assertThat(receivedEvents.awaitOf("accounts.deleted", accountId))
                .singleElement()
                .satisfies(event -> {
                    assertThat(event.eventId()).isNotBlank();
                    assertThat(event.version()).isEqualTo(1);
                    assertThat(ReceivedEvents.payload(event).fieldNames())
                            .toIterable()
                            .containsExactlyInAnyOrder("accountId", "deletedAt");
                });
    }

    // ACC-FR-03-INT-TST-02
    @Test
    void a_new_account_is_announced_but_a_refused_one_is_not() {
        String email = newEmail();
        String reader = signUp(newBrowser(), email, GOOD_PASSWORD).text("accountId");
        String author = createStaff(systemAdministrator(), newEmail(), "AUTHOR").text("accountId");
        receivedEvents.awaitOf("accounts.created", author);
        int before = receivedEvents.count();

        signUp(newBrowser(), email, GOOD_PASSWORD);

        // Events arrive in order: once the next account's event is here, a refused one's would be too.
        String next = signUp(newBrowser(), newEmail(), GOOD_PASSWORD).text("accountId");
        receivedEvents.awaitOf("accounts.created", next);
        assertThat(receivedEvents.count()).isEqualTo(before + 1);
        assertThat(receivedEvents.awaitOf("accounts.created", reader))
                .singleElement()
                .satisfies(event -> assertThat(ReceivedEvents.payload(event).path("roles"))
                        .extracting(role -> role.asText())
                        .containsExactly("READER"));
        assertThat(receivedEvents.awaitOf("accounts.created", author)).hasSize(1);
    }

    private AccountAnswer ask(AccountId accountId) {
        return applicationContext.getBean(GetAccount.class).execute(accountId);
    }

    private static AccountId idOf(Browser person) {
        return new AccountId(UUID.fromString(me(person).text("accountId")));
    }
}
