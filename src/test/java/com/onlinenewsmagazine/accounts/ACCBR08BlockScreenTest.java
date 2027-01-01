package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** ACC-BR-08: the block screen lasts until the blocked account is deleted. */
class ACCBR08BlockScreenTest extends MagazineTest {

    private static final String TOKEN = "magazine_token";
    private static final String MARK = "magazine_block";
    private static final String REASON = "Insulted other readers";

    // ACC-BR-08-E2E-TST-01, NEWS-BR-11-E2E-TST-05
    @Test
    void whoever_was_signed_in_when_blocked_still_sees_only_the_reason_days_later() {
        assertStillBlockedDaysLater(browserWithBlockScreen());
    }

    // ACC-BR-08-E2E-TST-01, NEWS-BR-11-E2E-TST-05
    @Test
    void whoever_learned_of_the_block_while_signing_in_still_sees_only_the_reason_days_later() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);
        block(systemAdministrator(), email, REASON);
        Browser browser = newBrowser();
        signIn(browser, email, GOOD_PASSWORD);

        assertStillBlockedDaysLater(browser);
    }

    // ACC-BR-08-E2E-TST-01
    @Test
    void another_account_does_not_get_around_the_screen() {
        Browser browser = browserWithBlockScreen();
        String other = newEmail();
        signUp(newBrowser(), other, GOOD_PASSWORD);

        assertBlocked(signIn(browser, other, GOOD_PASSWORD));
    }

    // ACC-BR-08-E2E-TST-01
    @Test
    void the_mark_is_protected_and_lasts_for_years() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);
        block(systemAdministrator(), email, REASON);

        Answer refused = signIn(newBrowser(), email, GOOD_PASSWORD);

        assertThat(refused.setCookies())
                .singleElement()
                .asString()
                .startsWith(MARK)
                .contains("HttpOnly", "SameSite=Strict", "Secure", "Max-Age=315360000");
    }

    // ACC-BR-08-E2E-TST-01
    @Test
    void a_token_is_no_mark_and_a_mark_is_no_token() {
        Browser reader = signedInReader();
        String email = me(reader).text("email");
        String token = reader.cookies().get(TOKEN);
        String mark = browserWithBlockScreen().cookies().get(MARK);
        block(systemAdministrator(), email, REASON);
        Browser stranger = newBrowser();

        stranger.putCookie(MARK, token);
        assertThat(me(stranger).status()).isEqualTo(401);

        stranger.dropCookie(MARK);
        stranger.putCookie(TOKEN, mark);
        assertThat(me(stranger).status()).isEqualTo(401);

        stranger.dropCookie(TOKEN);
        stranger.putCookie(MARK, mark.substring(0, mark.length() - 6) + "AAAAAA");
        assertThat(me(stranger).status()).isEqualTo(401);
    }

    // ACC-BR-08-E2E-TST-02
    @Test
    void after_the_deletion_the_next_visit_clears_the_screen() {
        clock.setTo(Instant.parse("2027-02-10T10:00:00Z"));
        Browser browser = signedInReader();
        String email = me(browser).text("email");
        block(systemAdministrator(), email, REASON);
        assertBlocked(me(browser));
        browser.dropCookie(TOKEN);
        clock.setTo(Instant.parse("2027-05-10T00:00:00Z"));
        awaitDeleted(email);

        Answer nextVisit = me(browser);

        assertThat(nextVisit.status()).as("a Visitor again").isEqualTo(401);
        assertThat(browser.cookies()).doesNotContainKey(MARK);
        assertThat(signUp(browser, newEmail(), GOOD_PASSWORD).status()).isEqualTo(201);
    }

    private Browser browserWithBlockScreen() {
        Browser browser = signedInReader();
        block(systemAdministrator(), me(browser).text("email"), REASON);
        me(browser);
        browser.dropCookie(TOKEN);
        return browser;
    }

    private void assertStillBlockedDaysLater(Browser notSignedIn) {
        assertThat(notSignedIn.cookies()).doesNotContainKey(TOKEN);
        clock.setTo(clock.instant().plus(Duration.ofDays(30)));

        assertBlocked(me(notSignedIn));
        assertBlocked(signUp(notSignedIn, newEmail(), GOOD_PASSWORD));
    }

    private static void assertBlocked(Answer answer) {
        assertThat(answer.status()).isEqualTo(403);
        assertThat(answer.text("code")).isEqualTo("blocked");
        assertThat(answer.text("message")).isEqualTo(REASON);
    }
}
