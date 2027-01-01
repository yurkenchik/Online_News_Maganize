package com.onlinenewsmagazine.accounts.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.onlinenewsmagazine.accounts.domain.error.AlreadyBlockedException;
import com.onlinenewsmagazine.accounts.domain.error.NotAllowedException;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** The rules an account keeps by itself, whoever calls it. */
class AccountTest {

    private static final Instant NOW = Instant.parse("2027-02-10T10:00:00Z");
    private static final PasswordHash HASH = new PasswordHash("a hash");
    private static final Actor SYSTEM = administrator(AdministratorLevel.SYSTEM);
    private static final Actor HUMAN = administrator(AdministratorLevel.HUMAN);

    // ACC-BR-05-UNIT-TST-01
    @Test
    void only_a_system_administrator_opens_an_administrators_account() {
        assertThatThrownBy(() -> staff(HUMAN, Role.ADMINISTRATOR)).isInstanceOf(NotAllowedException.class);

        assertThat(staff(SYSTEM, Role.ADMINISTRATOR).roles()).containsExactly(Role.ADMINISTRATOR);
    }

    // ACC-BR-05-UNIT-TST-01
    @Test
    void nobody_but_an_administrator_opens_a_staff_account() {
        Actor author = new Actor(newId(), Set.of(Role.AUTHOR), Optional.empty());

        assertThatThrownBy(() -> staff(author, Role.AUTHOR)).isInstanceOf(NotAllowedException.class);
    }

    // ACC-BR-10-UNIT-TST-01
    @Test
    void a_blocked_account_changes_nothing_about_its_password() {
        Account account = staff(SYSTEM, Role.AUTHOR);
        account.block("Insulted other readers", SYSTEM, NOW);

        assertThatThrownBy(() -> account.changePassword(new PasswordHash("another"), NOW))
                .isInstanceOf(AlreadyBlockedException.class);
        assertThatThrownBy(() -> account.keepFirstPassword(NOW)).isInstanceOf(AlreadyBlockedException.class);

        assertThat(account.passwordHash()).contains(HASH);
        assertThat(account.firstPasswordOffer()).isTrue();
    }

    // ACC-BR-11-UNIT-TST-01
    @Test
    void setting_the_roles_a_person_already_holds_changes_nothing() {
        Account account = staff(SYSTEM, Role.AUTHOR);
        account.takeChanges();

        assertThat(account.setRoles(Set.of(Role.AUTHOR), SYSTEM, NOW)).isFalse();
        assertThat(account.takeChanges()).isEmpty();
        assertThat(account.setRoles(Set.of(Role.EDITOR), SYSTEM, NOW)).isTrue();
    }

    // ACC-BR-06-UNIT-TST-01
    @Test
    void the_first_password_offer_is_answered_once() {
        Account account = staff(SYSTEM, Role.AUTHOR);

        assertThat(account.keepFirstPassword(NOW)).isTrue();
        assertThat(account.keepFirstPassword(NOW)).isFalse();
    }

    private static Account staff(Actor openedBy, Role role) {
        return Account.createStaff(newId(), new EmailAddress("person@example.com"), HASH, Set.of(role), openedBy, NOW);
    }

    private static Actor administrator(AdministratorLevel level) {
        return new Actor(newId(), Set.of(Role.ADMINISTRATOR), Optional.of(level));
    }

    private static AccountId newId() {
        return new AccountId(UUID.randomUUID());
    }
}
