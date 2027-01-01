package com.onlinenewsmagazine.accounts.application.command;

import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.Role;
import java.util.Set;

/** A staff account to open, and who opens it; it never shows itself in a log. */
public record CreateStaffAccountCommand(String email, String password, Set<Role> roles, Actor actor) {

    @Override
    public String toString() {
        return "CreateStaffAccountCommand[hidden]";
    }
}
