package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-06: at their first sign-in, a staff member is offered to change the password they were given. */
class ACCBR06FirstPasswordOfferTest extends MagazineTest {

    private static final String NEW_PASSWORD = "Evening-Paper-2";

    // ACC-BR-06-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"AUTHOR", "EDITOR", "ADMINISTRATOR"})
    void a_new_staff_member_gets_the_offer_when_they_sign_in(String role) {
        String email = newEmail();
        createStaff(systemAdministrator(), email, role);

        assertThat(isOffered(signIn(newBrowser(), email, GOOD_PASSWORD))).isTrue();
    }

    // ACC-BR-06-E2E-TST-01
    @Test
    void people_who_chose_their_own_password_get_no_offer() {
        assertThat(isOffered(me(signedInReader()))).isFalse();
        assertThat(isOffered(me(systemAdministrator()))).isFalse();
    }

    // ACC-BR-06-E2E-TST-02, ACC-BR-06-E2E-TST-04
    @Test
    void changing_the_password_answers_the_offer_for_good() {
        Browser author = staffMember("AUTHOR");
        String email = me(author).text("email");

        author.put("/v1/accounts/me/password", Map.of("newPassword", NEW_PASSWORD));

        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(401);
        Answer next = signIn(newBrowser(), email, NEW_PASSWORD);
        assertThat(next.status()).isEqualTo(201);
        assertThat(isOffered(next)).isFalse();
    }

    // ACC-BR-06-E2E-TST-03, ACC-BR-06-E2E-TST-04
    @Test
    void keeping_the_password_answers_the_offer_for_good() {
        Browser editor = staffMember("EDITOR");
        String email = me(editor).text("email");

        Answer kept = editor.put("/v1/accounts/me/first-password-offer", Map.of("answer", "KEEP"));

        assertThat(kept.status()).isEqualTo(204);
        assertThat(me(editor).status()).as("they carry on working").isEqualTo(200);
        Answer next = signIn(newBrowser(), email, GOOD_PASSWORD);
        assertThat(next.status()).isEqualTo(201);
        assertThat(isOffered(next)).isFalse();
    }

    // ACC-BR-06-E2E-TST-03
    @Test
    void a_request_without_an_answer_leaves_the_offer_open() {
        Browser editor = staffMember("EDITOR");

        Answer refused = editor.put("/v1/accounts/me/first-password-offer", Map.of());

        assertThat(refused.status()).isEqualTo(400);
        assertThat(isOffered(me(editor))).isTrue();
    }

    private static boolean isOffered(Answer answer) {
        assertThat(answer.body().has("firstPasswordOffer")).isTrue();
        return answer.body().path("firstPasswordOffer").asBoolean();
    }
}
