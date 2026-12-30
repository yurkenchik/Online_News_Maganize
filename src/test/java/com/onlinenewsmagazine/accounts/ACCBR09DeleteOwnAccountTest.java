package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

/** ACC-BR-09: only the person deletes their own account. */
class ACCBR09DeleteOwnAccountTest extends MagazineTest {

    @Autowired
    private JdbcClient database;

    // ACC-BR-09-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"READER", "AUTHOR", "EDITOR", "ADMINISTRATOR"})
    void whoever_deletes_their_account_is_signed_out_everywhere_and_erased(String role) {
        Browser phone = role.equals("READER") ? signedInReader() : staffMember(role);
        String email = me(phone).text("email");
        String accountId = me(phone).text("accountId");
        Browser laptop = signedIn(email);

        assertThat(phone.delete("/v1/accounts/me").status()).isEqualTo(204);

        assertThat(phone.cookies()).isEmpty();
        assertThat(me(laptop).status()).isEqualTo(401);
        assertThat(laptop.cookies()).isEmpty();
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(401);
        assertThat(database.sql("SELECT num_nulls(email, password_hash) FROM accounts.account WHERE id = :id")
                        .param("id", UUID.fromString(accountId))
                        .query(Integer.class)
                        .single())
                .as("the ID is remembered, the email and the password are not")
                .isEqualTo(2);
        assertThat(signUp(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    // ACC-BR-09-E2E-TST-02
    @Test
    void an_administrator_cannot_delete_the_account_of_another_person() {
        Browser reader = signedInReader();
        String path = "/v1/accounts/" + me(reader).text("accountId");

        assertThat(systemAdministrator().delete(path).status()).isGreaterThanOrEqualTo(400);
        assertThat(staffMember("ADMINISTRATOR").delete(path).status()).isGreaterThanOrEqualTo(400);
        assertThat(newBrowser().delete("/v1/accounts/me").status()).isEqualTo(401);

        assertThat(me(reader).status()).isEqualTo(200);
    }

    // ACC-BR-09-E2E-TST-03
    @Test
    void a_system_administrator_cannot_delete_their_account_in_the_application() {
        Browser administrator = systemAdministrator();

        assertThat(administrator.delete("/v1/accounts/me").status()).isEqualTo(403);

        assertThat(me(administrator).status()).isEqualTo(200);
    }

    // ACC-BR-09-E2E-TST-04
    @Test
    void a_blocked_person_cannot_delete_their_account() {
        Browser reader = signedInReader();
        String email = me(reader).text("email");
        block(systemAdministrator(), email, "Insulted other readers");

        assertThat(reader.delete("/v1/accounts/me").text("code")).isEqualTo("blocked");

        assertThat(find(systemAdministrator(), email).status()).isEqualTo(200);
    }
}
