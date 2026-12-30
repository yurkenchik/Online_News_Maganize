package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** ACC-BR-02: one email opens one account, and letter case counts. */
class ACCBR02OneAccountPerEmailTest extends MagazineTest {

    private static final String OTHER_PASSWORD = "Evening-Paper-2";

    // ACC-BR-02-E2E-TST-01
    @Test
    void a_taken_email_is_refused_and_the_first_account_stays_as_it_was() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);

        Answer refused = signUp(newBrowser(), email, OTHER_PASSWORD);

        assertThat(refused.status()).isEqualTo(409);
        assertThat(refused.text("code")).isEqualTo("accounts.email-taken");
        assertThat(refused.text("message")).containsIgnoringCase("taken");
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    // ACC-BR-02-E2E-TST-01
    @Test
    void of_sign_ups_with_one_email_at_the_same_moment_only_one_succeeds() {
        String email = newEmail();

        List<CompletableFuture<Answer>> attempts = IntStream.range(0, 4)
                .mapToObj(attempt -> CompletableFuture.supplyAsync(() -> signUp(newBrowser(), email, GOOD_PASSWORD)))
                .toList();

        assertThat(attempts.stream().map(attempt -> attempt.join().status()))
                .containsExactlyInAnyOrder(201, 409, 409, 409);
    }

    // ACC-BR-02-E2E-TST-02
    @Test
    void an_email_in_another_letter_case_opens_a_separate_account() {
        String lower = newEmail();
        String capital = "P" + lower.substring(1);
        Browser first = newBrowser();
        Browser second = newBrowser();

        assertThat(signUp(first, capital, GOOD_PASSWORD).status()).isEqualTo(201);
        assertThat(signUp(second, lower, OTHER_PASSWORD).status()).isEqualTo(201);

        assertThat(signIn(first, capital, GOOD_PASSWORD).text("email")).isEqualTo(capital);
        assertThat(signIn(second, lower, OTHER_PASSWORD).text("email")).isEqualTo(lower);
    }

    // ACC-BR-02-E2E-TST-03
    @Test
    void signing_in_with_another_letter_case_does_not_open_the_account() {
        String lower = newEmail();
        String capital = "P" + lower.substring(1);
        Browser owner = newBrowser();
        signUp(owner, capital, GOOD_PASSWORD);

        signIn(owner, lower, GOOD_PASSWORD);

        assertThat(owner.get("/v1/accounts/me").status()).isEqualTo(401);
    }
}
