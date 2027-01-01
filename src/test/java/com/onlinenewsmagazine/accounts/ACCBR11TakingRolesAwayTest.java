package com.onlinenewsmagazine.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.onlinenewsmagazine.support.Answer;
import com.onlinenewsmagazine.support.Browser;
import com.onlinenewsmagazine.support.MagazineTest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** ACC-BR-11: taking a role away leaves the person's other roles as they are. */
class ACCBR11TakingRolesAwayTest extends MagazineTest {

    // ACC-BR-11-E2E-TST-01
    @Test
    void an_author_who_is_also_a_reader_stays_a_reader() {
        assertThat(rolesAfter(List.of("AUTHOR", "READER"), List.of("READER"))).isEqualTo(List.of("READER"));
    }

    // ACC-BR-11-E2E-TST-02
    @Test
    void an_editor_who_is_also_an_author_stays_an_author_and_becomes_no_reader() {
        assertThat(rolesAfter(List.of("EDITOR", "AUTHOR"), List.of("AUTHOR"))).isEqualTo(List.of("AUTHOR"));
    }

    // ACC-BR-11-E2E-TST-03
    @Test
    void a_person_who_loses_their_only_role_can_still_sign_in_but_does_nothing_more_than_a_visitor() {
        Browser administrator = systemAdministrator();
        String email = newEmail();
        createStaff(administrator, email, "ADMINISTRATOR");

        setRoles(administrator, email, List.of());

        Browser person = signedIn(email);
        assertThat(me(person).status()).isEqualTo(200);
        assertThat(me(person).texts("roles")).isEmpty();
        assertThat(me(person).body().path("administratorLevel").isNull()).isTrue();
        assertThat(createStaff(person, newEmail(), "AUTHOR").status()).isEqualTo(403);
    }

    // ACC-BR-11-E2E-TST-01
    @Test
    void a_role_taken_away_stops_working_at_the_next_request() {
        Browser administrator = systemAdministrator();
        String email = newEmail();
        createStaff(administrator, email, "ADMINISTRATOR");
        Browser person = signedIn(email);
        assertThat(createStaff(person, newEmail(), "AUTHOR").status()).isEqualTo(201);

        setRoles(administrator, email, List.of("READER"));

        assertThat(createStaff(person, newEmail(), "AUTHOR").status()).isEqualTo(403);
    }

    // NEWS-BR-05-E2E-TST-01
    @Test
    void administrator_is_never_combined_with_author_or_editor_in_either_direction() {
        Browser administrator = systemAdministrator();
        String author = newEmail();
        String colleague = newEmail();
        createStaff(administrator, author, "AUTHOR");
        createStaff(administrator, colleague, "ADMINISTRATOR");

        assertThat(setRoles(administrator, author, List.of("AUTHOR", "ADMINISTRATOR"))
                        .status())
                .isEqualTo(422);
        assertThat(setRoles(administrator, author, List.of("ADMINISTRATOR")).status())
                .as("Author is taken away first, in a step of its own")
                .isEqualTo(422);
        assertThat(setRoles(administrator, colleague, List.of("ADMINISTRATOR", "EDITOR"))
                        .status())
                .isEqualTo(422);
        assertThat(find(administrator, author).texts("roles")).isEqualTo(List.of("AUTHOR"));
        assertThat(find(administrator, colleague).texts("roles")).isEqualTo(List.of("ADMINISTRATOR"));
    }

    // NEWS-BR-05-E2E-TST-02
    @Test
    void an_editor_may_become_an_author_and_any_staff_member_a_reader() {
        assertThat(rolesAfter(List.of("EDITOR"), List.of("EDITOR", "AUTHOR"))).isEqualTo(List.of("AUTHOR", "EDITOR"));
        assertThat(rolesAfter(List.of("ADMINISTRATOR"), List.of("ADMINISTRATOR", "READER")))
                .isEqualTo(List.of("READER", "ADMINISTRATOR"));
    }

    // ACC-BR-11-E2E-TST-01
    @Test
    void only_an_administrator_allowed_to_govern_the_person_takes_a_role_away() {
        Browser system = systemAdministrator();
        String author = newEmail();
        String colleague = newEmail();
        createStaff(system, author, "AUTHOR");
        createStaff(system, colleague, "ADMINISTRATOR");
        Browser human = staffMember("ADMINISTRATOR");
        String systemId = me(system).text("accountId");
        String authorId = find(system, author).text("accountId");

        assertThat(setRoles(human, colleague, List.of()).status()).isEqualTo(403);
        assertThat(putRoles(human, systemId, List.of()).status()).isEqualTo(403);
        assertThat(putRoles(system, systemId, List.of()).status()).isEqualTo(403);
        assertThat(putRoles(staffMember("EDITOR"), authorId, List.of()).status())
                .isEqualTo(403);
        assertThat(putRoles(newBrowser(), authorId, List.of()).status()).isEqualTo(401);
        assertThat(putRoles(human, UUID.randomUUID().toString(), List.of()).status())
                .isEqualTo(404);
        assertThat(setRoles(human, author, List.of()).status()).isEqualTo(200);
    }

    // ACC-BR-11-E2E-TST-01
    @Test
    void only_administrators_find_a_person_by_email() {
        String email = newEmail();
        signUp(newBrowser(), email, GOOD_PASSWORD);

        assertThat(find(staffMember("ADMINISTRATOR"), email).text("email")).isEqualTo(email);
        assertThat(find(systemAdministrator(), newEmail()).status()).isEqualTo(404);
        assertThat(find(signedInReader(), email).status()).isEqualTo(403);
        assertThat(find(newBrowser(), email).status()).isEqualTo(401);
    }

    private List<String> rolesAfter(List<String> before, List<String> after) {
        Browser administrator = systemAdministrator();
        String email = newEmail();
        createStaff(administrator, email, before.toArray(String[]::new));
        assertThat(setRoles(administrator, email, after).status()).isEqualTo(200);
        return me(signedIn(email)).texts("roles");
    }

    private static Answer setRoles(Browser administrator, String email, List<String> roles) {
        return putRoles(administrator, find(administrator, email).text("accountId"), roles);
    }

    private static Answer putRoles(Browser administrator, String accountId, List<String> roles) {
        return administrator.put("/v1/accounts/" + accountId + "/roles", Map.of("roles", roles));
    }
}
