package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.accounts.application.published.AccountAnswer;
import com.onlinenewsmagazine.accounts.application.published.GetAccount;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Role;
import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

/** NEWS-BR-13: a person can have an account, and the Administrator decides who is staff. */
class NEWSBR13AccountsForEveryoneTest extends MagazineTest {

    private static final Pattern LOCAL_LINK = Pattern.compile("(?:href|src)=\"(/[^\"]*)\"");

    @Autowired
    private GetAccount getAccount;

    // NEWS-BR-13-E2E-TST-01, NEWS-BR-13-E2E-TST-02
    @ParameterizedTest
    @CsvSource({
        "/accounts/sign-up.html, sign-up",
        "/accounts/sign-in.html, sign-in",
        "/accounts/my-account.html, answer-first-password-offer",
        "/accounts/my-account.html, change-password",
        "/accounts/my-account.html, sign-out",
        "/accounts/my-account.html, delete-account",
        "/accounts/administration.html, find-person",
        "/accounts/administration.html, create-staff",
        "/accounts/administration.html, set-roles",
        "/accounts/administration.html, block",
    })
    void every_function_has_its_place_on_a_page(String page, String action) {
        assertThat(pageText(page)).contains("data-action=\"" + action + "\"");
    }

    // NEWS-BR-13-E2E-TST-01
    @ParameterizedTest
    @ValueSource(
            strings = {
                "/",
                "/accounts/sign-up.html",
                "/accounts/sign-in.html",
                "/accounts/my-account.html",
                "/accounts/administration.html"
            })
    void every_page_shares_the_script_that_shows_a_block_and_has_no_broken_link(String page) {
        String text = pageText(page);

        assertThat(text).contains("src=\"/shared/magazine.js\"");
        assertThat(LOCAL_LINK.matcher(text).results().map(link -> link.group(1)))
                .isNotEmpty()
                .allSatisfy(link ->
                        assertThat(newBrowser().get(link).status()).as(link).isEqualTo(200));
    }

    // NEWS-BR-13-E2E-TST-01
    @Test
    void a_visitor_signs_up_and_can_sign_in_to_the_account() {
        String email = newEmail();

        assertThat(signUp(newBrowser(), email, GOOD_PASSWORD).status()).isEqualTo(201);

        assertThat(me(signedIn(email)).text("email")).isEqualTo(email);
    }

    // NEWS-BR-13-E2E-TST-02
    @ParameterizedTest
    @ValueSource(strings = {"AUTHOR", "EDITOR"})
    void a_staff_member_acts_in_a_role_until_it_is_taken_away(String role) {
        Browser administrator = systemAdministrator();
        String email = newEmail();
        String id = createStaff(administrator, email, role).text("accountId");
        Browser person = signedIn(email);
        assertThat(me(person).texts("roles")).isEqualTo(List.of(role));
        assertThat(rolesKnownToOtherModules(id)).isEqualTo(Set.of(Role.valueOf(role)));

        administrator.put("/v1/accounts/" + id + "/roles", Map.of("roles", List.of()));

        assertThat(me(person).texts("roles")).isEmpty();
        assertThat(rolesKnownToOtherModules(id)).isEmpty();
    }

    private Set<Role> rolesKnownToOtherModules(String id) {
        return Optional.of(getAccount.execute(new AccountId(UUID.fromString(id))))
                .map(AccountAnswer.Existing.class::cast)
                .orElseThrow()
                .roles();
    }

    private String pageText(String path) {
        Answer answer = newBrowser().get(path);
        assertThat(answer.status()).as(path).isEqualTo(200);
        return answer.body().asText();
    }
}
