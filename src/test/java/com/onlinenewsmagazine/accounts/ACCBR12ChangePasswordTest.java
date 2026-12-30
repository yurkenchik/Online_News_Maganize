package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-12: anyone can change their password at any time. */
class ACCBR12ChangePasswordTest extends MagazineTest {

    private static final String NEW_PASSWORD = "Evening-Paper-2";

    // ACC-BR-12-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"READER", "AUTHOR", "EDITOR", "ADMINISTRATOR"})
    void only_the_new_password_works_and_this_device_stays_signed_in(String role) {
        Browser person = role.equals("READER") ? signedInReader() : staffMember(role);
        String email = me(person).text("email");

        assertThat(changePassword(person, NEW_PASSWORD).status()).isEqualTo(204);

        assertThat(me(person).status()).isEqualTo(200);
        assertThat(signIn(newBrowser(), email, NEW_PASSWORD).status()).isEqualTo(201);
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(401);
    }

    // ACC-BR-12-E2E-TST-01
    @Test
    void every_other_device_must_sign_in_again() {
        Browser phone = signedInReader();
        String email = me(phone).text("email");
        Browser laptop = signedIn(email);

        changePassword(phone, NEW_PASSWORD);

        assertThat(me(laptop).status()).isEqualTo(401);
        assertThat(laptop.cookies()).as("the old token is thrown away").isEmpty();
        assertThat(signIn(laptop, email, NEW_PASSWORD).status()).isEqualTo(201);
        assertThat(me(laptop).status()).isEqualTo(200);
    }

    // ACC-BR-12-E2E-TST-02
    @Test
    void an_unacceptable_new_password_changes_nothing_and_says_why() {
        Browser reader = signedInReader();
        String email = me(reader).text("email");

        Answer refused = changePassword(reader, "Evening-Paper");

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.texts("details")).containsExactly("at least one digit");
        assertThat(me(reader).status()).isEqualTo(200);
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    // ACC-BR-12-E2E-TST-03
    @Test
    void nobody_changes_the_password_of_another_person() {
        Browser reader = signedInReader();
        String email = me(reader).text("email");
        String accountId = me(reader).text("accountId");

        Answer refused = systemAdministrator()
                .put("/v1/accounts/" + accountId + "/password", Map.of("newPassword", NEW_PASSWORD));

        assertThat(refused.status()).isEqualTo(404);
        assertThat(changePassword(newBrowser(), NEW_PASSWORD).status()).isEqualTo(401);
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    private static Answer changePassword(Browser person, String newPassword) {
        return person.put("/v1/accounts/me/password", Map.of("newPassword", newPassword));
    }
}
