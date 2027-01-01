package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-01: a Visitor becomes a Reader by giving an email and a password. */
class ACCBR01SignUpTest extends MagazineTest {

    // ACC-BR-01-E2E-TST-01
    @Test
    void a_visitor_who_signs_up_is_a_reader_and_can_sign_in() {
        Browser visitor = newBrowser();
        String email = newEmail();

        Answer signedUp = signUp(visitor, email, GOOD_PASSWORD);
        Answer signedIn = signIn(visitor, email, GOOD_PASSWORD);
        Answer me = visitor.get("/v1/accounts/me");

        assertThat(signedUp.status()).isEqualTo(201);
        assertThat(signedIn.status()).isEqualTo(201);
        assertThat(me.status()).isEqualTo(200);
        assertThat(me.text("email")).isEqualTo(email);
        assertThat(me.texts("roles")).isEqualTo(List.of("READER"));
    }

    // ACC-BR-01-E2E-TST-01
    @Test
    void a_visitor_opens_the_magazine_without_being_asked_who_they_are() {
        assertThat(newBrowser().get("/").status()).isEqualTo(200);
    }

    // ACC-BR-01-E2E-TST-02
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(
            strings = {"  ", "no-at-sign.example.com", "@example.com", "two@@example.com", "name@", "a b@example.com"})
    void a_missing_or_malformed_email_is_refused_with_what_to_correct(String email) {
        Answer refused = newBrowser().post("/v1/accounts", body(email, GOOD_PASSWORD));

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.text("code")).isEqualTo("accounts.email-not-valid");
        assertThat(refused.text("message")).containsIgnoringCase("email");
    }

    // ACC-BR-01-E2E-TST-02
    @ParameterizedTest
    @NullAndEmptySource
    void a_missing_password_is_refused_and_opens_no_account(String password) {
        Browser visitor = newBrowser();
        String email = newEmail();

        Answer refused = visitor.post("/v1/accounts", body(email, password));

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.text("message")).containsIgnoringCase("password");
        assertThat(signUp(visitor, email, GOOD_PASSWORD).status())
                .as("the refused attempt did not take the email")
                .isEqualTo(201);
    }

    // ACC-BR-01-E2E-TST-03
    @ParameterizedTest
    @ValueSource(strings = {"AUTHOR", "EDITOR", "ADMINISTRATOR"})
    void signing_up_never_gives_a_staff_role(String staffRole) {
        Browser visitor = newBrowser();
        String email = newEmail();
        Map<String, Object> asking = body(email, GOOD_PASSWORD);
        asking.put("roles", List.of(staffRole));

        visitor.post("/v1/accounts", asking);
        signIn(visitor, email, GOOD_PASSWORD);

        assertThat(visitor.get("/v1/accounts/me").texts("roles")).isEqualTo(List.of("READER"));
    }

    // ACC-BR-01-E2E-TST-02
    @Test
    void a_request_that_cannot_be_read_is_refused_in_the_magazines_own_words() {
        Answer refused = newBrowser().postRaw("/v1/accounts", "{\"email\": ");

        assertThat(refused.status()).isEqualTo(400);
        assertThat(refused.text("code")).isEqualTo("platform.not-readable");
        assertThat(refused.text("message")).isNotBlank();
    }

    private static Map<String, Object> body(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        return body;
    }
}
