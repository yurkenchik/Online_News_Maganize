package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-05: staff accounts are created only by an Administrator. */
class ACCBR05StaffAccountsTest extends MagazineTest {

    // ACC-BR-05-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"AUTHOR", "EDITOR"})
    void an_administrator_of_either_level_creates_authors_and_editors(String role) {
        for (Browser administrator : List.of(systemAdministrator(), staffMember("ADMINISTRATOR"))) {
            String email = newEmail();

            Answer created = createStaff(administrator, email, role);

            assertThat(created.status()).isEqualTo(201);
            assertThat(me(signedIn(email)).texts("roles")).isEqualTo(List.of(role));
        }
    }

    // ACC-BR-05-E2E-TST-01
    @Test
    void a_staff_member_may_hold_several_roles_but_never_administrator_with_author_or_editor() {
        Browser administrator = systemAdministrator();

        assertThat(createStaff(administrator, newEmail(), "AUTHOR", "EDITOR", "READER")
                        .status())
                .isEqualTo(201);
        assertThat(createStaff(administrator, newEmail(), "ADMINISTRATOR", "EDITOR")
                        .text("code"))
                .isEqualTo("accounts.roles-not-valid");
        assertThat(createStaff(administrator, newEmail(), "ADMINISTRATOR", "AUTHOR")
                        .status())
                .isEqualTo(422);
    }

    // ACC-BR-05-E2E-TST-01
    @Test
    void a_staff_account_needs_a_staff_role() {
        Browser administrator = systemAdministrator();

        assertThat(createStaff(administrator, newEmail()).status()).isEqualTo(422);
        assertThat(createStaff(administrator, newEmail(), "READER").status()).isEqualTo(422);
        assertThat(administrator
                        .post("/v1/accounts/staff", credentials(newEmail(), GOOD_PASSWORD))
                        .status())
                .isEqualTo(422);
    }

    // ACC-BR-05-E2E-TST-01
    @Test
    void a_role_list_with_an_empty_entry_is_refused() {
        Browser administrator = systemAdministrator();
        String authorId = createStaff(administrator, newEmail(), "AUTHOR").text("accountId");
        List<String> emptyEntry = Collections.singletonList(null);

        Answer creating = administrator.post(
                "/v1/accounts/staff", Map.of("email", newEmail(), "password", GOOD_PASSWORD, "roles", emptyEntry));
        Answer changing = administrator.put("/v1/accounts/" + authorId + "/roles", Map.of("roles", emptyEntry));

        assertThat(List.of(creating.status(), changing.status())).containsOnly(400);
    }

    // ACC-BR-05-E2E-TST-02
    @Test
    void a_system_administrator_creates_a_human_administrator() {
        String email = newEmail();

        assertThat(createStaff(systemAdministrator(), email, "ADMINISTRATOR").status())
                .isEqualTo(201);

        Answer created = me(signedIn(email));
        assertThat(created.texts("roles")).isEqualTo(List.of("ADMINISTRATOR"));
        assertThat(created.text("administratorLevel")).isEqualTo("HUMAN");
    }

    // ACC-BR-05-E2E-TST-03
    @Test
    void a_human_administrator_cannot_create_an_administrator() {
        String email = newEmail();

        Answer refused = createStaff(staffMember("ADMINISTRATOR"), email, "ADMINISTRATOR");

        assertThat(refused.status()).isEqualTo(403);
        assertThat(refused.text("code")).isEqualTo("accounts.not-allowed");
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(401);
    }

    // ACC-BR-05-E2E-TST-03
    @Test
    void nobody_else_creates_accounts_for_others() {
        assertThat(createStaff(signedInReader(), newEmail(), "AUTHOR").status()).isEqualTo(403);
        assertThat(createStaff(staffMember("AUTHOR"), newEmail(), "AUTHOR").status())
                .isEqualTo(403);
        assertThat(createStaff(staffMember("EDITOR"), newEmail(), "AUTHOR").status())
                .isEqualTo(403);
        assertThat(createStaff(newBrowser(), newEmail(), "AUTHOR").status()).isEqualTo(401);
    }

    // ACC-BR-05-E2E-TST-04
    @Test
    void a_signed_up_reader_is_never_made_staff() {
        String email = newEmail();
        String accountId = signUp(newBrowser(), email, GOOD_PASSWORD).text("accountId");

        Answer refused = systemAdministrator()
                .put("/v1/accounts/" + accountId + "/roles", Map.of("roles", List.of("READER", "AUTHOR")));

        assertThat(refused.status()).isEqualTo(409);
        assertThat(refused.text("code")).isEqualTo("accounts.signed-up-never-staff");
        assertThat(me(signedIn(email)).texts("roles")).isEqualTo(List.of("READER"));
    }

    // ACC-BR-02-E2E-TST-01
    @Test
    void a_staff_account_cannot_take_an_email_that_is_taken() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);

        assertThat(createStaff(systemAdministrator(), email, "AUTHOR").text("code"))
                .isEqualTo("accounts.email-taken");
    }

    // ACC-BR-03-E2E-TST-02
    @Test
    void a_first_password_meets_the_same_rule() {
        Answer refused = systemAdministrator()
                .post(
                        "/v1/accounts/staff",
                        Map.of("email", newEmail(), "password", "short", "roles", List.of("AUTHOR")));

        assertThat(refused.text("code")).isEqualTo("accounts.password-not-accepted");
    }
}
