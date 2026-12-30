package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** ACC-BR-04: a person signs in with their email and password. */
class ACCBR04SignInTest extends MagazineTest {

    private static final String TOKEN = "magazine_token";

    // ACC-BR-04-E2E-TST-01
    @Test
    void the_right_details_sign_a_person_in_with_all_their_roles() {
        Browser reader = newBrowser();
        String email = newEmail();
        signUp(reader, email, GOOD_PASSWORD);

        Answer signedIn = signIn(reader, email, GOOD_PASSWORD);

        assertThat(signedIn.status()).isEqualTo(201);
        assertThat(signedIn.texts("roles")).isEqualTo(List.of("READER"));
        assertThat(reader.get("/v1/accounts/me").text("email")).isEqualTo(email);
    }

    // ACC-BR-04-E2E-TST-01
    @Test
    void the_token_is_kept_where_page_scripts_and_other_sites_cannot_reach_it() {
        Browser reader = signedInReader();
        String token = reader.cookies().get(TOKEN);

        Answer signedIn = signIn(reader, reader.get("/v1/accounts/me").text("email"), GOOD_PASSWORD);

        assertThat(signedIn.setCookies()).singleElement().asString().contains("HttpOnly", "SameSite=Strict", "Secure");
        assertThat(token).isNotBlank();
        assertThat(signedIn.body().toString()).doesNotContain(reader.cookies().get(TOKEN));
    }

    // ACC-BR-04-E2E-TST-01
    @Test
    void after_24_hours_the_person_signs_in_again() {
        Browser reader = signedInReader();

        clock.setTo(clock.instant().plus(Duration.ofHours(23)));
        assertThat(reader.get("/v1/accounts/me").status()).isEqualTo(200);

        clock.setTo(clock.instant().plus(Duration.ofHours(2)));
        assertThat(reader.get("/v1/accounts/me").status()).isEqualTo(401);
    }

    // ACC-BR-04-E2E-TST-01
    @Test
    void a_person_can_sign_out() {
        Browser reader = signedInReader();

        Answer signedOut = reader.delete("/v1/accounts/sessions/current");

        assertThat(signedOut.status()).isEqualTo(204);
        assertThat(reader.cookies()).doesNotContainKey(TOKEN);
        assertThat(reader.get("/v1/accounts/me").status()).isEqualTo(401);
    }

    // ACC-BR-04-E2E-TST-02
    @Test
    void a_wrong_password_and_an_unknown_email_get_the_same_refusal() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);
        Browser stranger = newBrowser();

        Answer wrongPassword = signIn(stranger, email, "Wrong-Paper-9");
        Answer unknownEmail = signIn(stranger, newEmail(), GOOD_PASSWORD);
        Answer notAnEmail = signIn(stranger, "nobody", GOOD_PASSWORD);

        assertThat(wrongPassword.status()).isEqualTo(401);
        assertThat(wrongPassword.text("code")).isEqualTo("accounts.wrong-sign-in-details");
        assertThat(unknownEmail.status()).isEqualTo(401);
        assertThat(unknownEmail.body()).isEqualTo(wrongPassword.body());
        assertThat(notAnEmail.status()).isEqualTo(401);
        assertThat(notAnEmail.body()).isEqualTo(wrongPassword.body());
        assertThat(stranger.cookies()).isEmpty();
    }

    // ACC-BR-04-E2E-TST-02
    @Test
    void a_changed_token_signs_nobody_in() {
        Browser reader = signedInReader();
        String token = reader.cookies().get(TOKEN);
        String signature = token.substring(token.lastIndexOf('.') + 1);

        reader.putCookie(TOKEN, token.replace(signature, new StringBuilder(signature).reverse()));

        assertThat(reader.get("/v1/accounts/me").status()).isEqualTo(401);
    }

    // ACC-BR-04-E2E-TST-03
    @Test
    void wrong_attempts_do_not_lock_the_account() {
        Browser reader = newBrowser();
        String email = newEmail();
        signUp(reader, email, GOOD_PASSWORD);

        for (int attempt = 0; attempt < 5; attempt++) {
            assertThat(signIn(reader, email, "Wrong-Paper-9").status()).isEqualTo(401);
        }

        assertThat(signIn(reader, email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    private Browser signedInReader() {
        Browser reader = newBrowser();
        String email = newEmail();
        signUp(reader, email, GOOD_PASSWORD);
        signIn(reader, email, GOOD_PASSWORD);
        return reader;
    }
}
