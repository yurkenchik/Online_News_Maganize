package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.accounts.application.command.SeedSystemAdministratorCommand;
import com.onlinenewsmagazine.accounts.application.usecase.SeedSystemAdministratorUseCase;
import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import com.onlinenewsmagazine.support.Seeder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.simple.JdbcClient;

/** ACC-FR-02: the first System Administrator comes from a separate seeder. */
@ExtendWith(OutputCaptureExtension.class)
class ACCFR02SeederTest extends MagazineTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private SeedSystemAdministratorUseCase seedSystemAdministratorUseCase;

    @BeforeEach
    @AfterEach
    void an_environment_without_administrators() {
        jdbcClient
                .sql("DELETE FROM accounts.account WHERE roles = 'ADMINISTRATOR'")
                .update();
    }

    // ACC-FR-02-INT-TST-01
    @Test
    void the_first_run_creates_one_system_administrator_who_can_sign_in() {
        String email = newEmail();

        int exitCode = Seeder.run(email, GOOD_PASSWORD);

        Browser administrator = newBrowser();
        assertThat(exitCode).isZero();
        assertThat(signIn(administrator, email, GOOD_PASSWORD).status()).isEqualTo(201);
        Answer me = administrator.get("/v1/accounts/me");
        assertThat(me.texts("roles")).isEqualTo(List.of("ADMINISTRATOR"));
        assertThat(me.text("administratorLevel")).isEqualTo("SYSTEM");
    }

    // ACC-FR-02-INT-TST-02
    @Test
    void a_second_run_changes_nothing_and_says_so(CapturedOutput output) {
        String first = newEmail();
        String second = newEmail();
        Seeder.run(first, GOOD_PASSWORD);

        int sameEmail = Seeder.run(first, "Evening-Paper-2");
        int otherEmail = Seeder.run(second, "Evening-Paper-2");

        assertThat(List.of(sameEmail, otherEmail)).containsOnly(0);
        assertThat(output).contains("There is already a System Administrator");
        assertThat(signIn(newBrowser(), first, GOOD_PASSWORD).status()).isEqualTo(201);
        assertThat(signIn(newBrowser(), first, "Evening-Paper-2").status()).isEqualTo(401);
        assertThat(signIn(newBrowser(), second, "Evening-Paper-2").status()).isEqualTo(401);
    }

    // ACC-FR-02-INT-TST-02
    @Test
    void two_runs_at_the_same_moment_give_one_system_administrator() {
        String first = newEmail();
        String second = newEmail();

        // Both seed inside this server: two servers can't start safely at once in one process.
        CompletableFuture.allOf(Stream.of(first, second)
                        .map(email -> CompletableFuture.runAsync(() -> seed(email)))
                        .toArray(CompletableFuture[]::new))
                .handle((nothing, theLaterOneIsRefused) -> nothing)
                .join();

        assertThat(Stream.of(first, second)
                        .map(email -> signIn(newBrowser(), email, GOOD_PASSWORD).status()))
                .containsExactlyInAnyOrder(201, 401);
    }

    // ACC-FR-02-INT-TST-03
    @Test
    void a_password_that_breaks_the_rule_creates_nothing_and_the_operator_is_told_why(CapturedOutput output) {
        String email = newEmail();

        int exitCode = Seeder.run(email, "Short-1");

        assertThat(exitCode).isNotZero();
        assertThat(output).contains("at least 10 characters").doesNotContain("Short-1");
        assertThat(signIn(newBrowser(), email, "Short-1").status()).isEqualTo(401);
        assertThat(Seeder.run(email, GOOD_PASSWORD)).isZero();
        assertThat(signIn(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);
    }

    private void seed(String email) {
        seedSystemAdministratorUseCase.execute(new SeedSystemAdministratorCommand(email, GOOD_PASSWORD));
    }
}
