package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** ACC-BR-03: a password meets one fixed rule wherever it is set. */
class ACCBR03PasswordRuleTest extends MagazineTest {

    // ACC-BR-03-E2E-TST-01
    @ParameterizedTest
    @ValueSource(strings = {"Abcdefg-10", "abcdefg1€Z", "Two words 1!", "Éclair-2026"})
    void a_password_that_just_meets_the_rule_is_accepted_and_works(String password) {
        Browser visitor = newBrowser();
        String email = newEmail();

        assertThat(signUp(visitor, email, password).status()).isEqualTo(201);
        assertThat(signIn(visitor, email, password).status()).isEqualTo(201);
    }

    // ACC-BR-03-E2E-TST-02
    @ParameterizedTest
    @CsvSource({
        "Abcdef-10, at least 10 characters",
        "abcdefg-10, at least one capital letter",
        "Abcdefg-hi, at least one digit",
        "Abcdefgh10, at least one special character",
        "Abcdefg 10, at least one special character"
    })
    void each_broken_part_of_the_rule_is_named(String password, String brokenPart) {
        Answer refused = signUp(newBrowser(), newEmail(), password);

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.text("code")).isEqualTo("accounts.password-not-accepted");
        assertThat(refused.texts("details")).containsExactly(brokenPart);
    }

    // ACC-BR-03-E2E-TST-02
    @Test
    void every_broken_part_is_named_at_once() {
        assertThat(signUp(newBrowser(), newEmail(), "abc").texts("details"))
                .containsExactly(
                        "at least 10 characters",
                        "at least one capital letter",
                        "at least one digit",
                        "at least one special character");
    }

    // ACC-BR-03-E2E-TST-03
    @ParameterizedTest
    @ValueSource(strings = {"Abcdefg-10ж", "Abcdefg-10λ", "Abcdefg-10字"})
    void a_letter_outside_the_latin_alphabet_is_refused_with_that_reason(String password) {
        Answer refused = signUp(newBrowser(), newEmail(), password);

        assertThat(refused.status()).isEqualTo(422);
        assertThat(refused.texts("details")).containsExactly("only letters of the Latin alphabet");
    }
}
