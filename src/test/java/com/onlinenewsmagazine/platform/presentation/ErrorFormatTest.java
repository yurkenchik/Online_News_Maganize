package com.onlinenewsmagazine.platform.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** ARC-111: whoever refuses a request, the answer has the same shape. */
class ErrorFormatTest extends MagazineTest {

    @Test
    void a_malformed_id_is_refused_in_the_magazines_own_shape() {
        Answer refused = systemAdministrator().post("/v1/accounts/not-an-id/blocks", Map.of("reason", "Insults"));

        assertRefused(refused, 400, "platform.bad-request");
    }

    @Test
    void an_unknown_address_is_refused_in_the_magazines_own_shape() {
        assertRefused(newBrowser().get("/v1/nothing-here"), 404, "platform.not-found");
    }

    @Test
    void a_method_the_address_does_not_know_is_refused_in_the_magazines_own_shape() {
        assertRefused(newBrowser().delete("/v1/accounts/sessions"), 405, "platform.method-not-allowed");
    }

    @Test
    void a_signed_out_browser_is_refused_in_the_same_shape() {
        Browser reader = signedInReader();
        Browser elsewhere = newBrowser();
        reader.cookies().forEach(elsewhere::putCookie);
        reader.delete("/v1/accounts/me");

        assertRefused(me(elsewhere), 401, "platform.signed-out");
    }

    private static void assertRefused(Answer answer, int status, String code) {
        assertThat(answer.status()).isEqualTo(status);
        assertThat(answer.text("code")).isEqualTo(code);
        assertThat(answer.text("message")).isNotBlank();
        assertThat(answer.body().fieldNames())
                .toIterable()
                .containsExactlyInAnyOrder("code", "message", "details", "retryable");
    }
}
