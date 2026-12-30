package com.onlinenewsmagazine.accounts.application.command;

/** The first System Administrator as the operator describes them; it never shows itself in a log. */
public record SeedSystemAdministratorCommand(String email, String password) {

    @Override
    public String toString() {
        return "SeedSystemAdministratorCommand[hidden]";
    }
}
