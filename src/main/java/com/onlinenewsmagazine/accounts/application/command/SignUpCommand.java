package com.onlinenewsmagazine.accounts.application.command;

/** What a Visitor gives to open an account; it never shows itself in a log. */
public record SignUpCommand(String email, String password) {

    @Override
    public String toString() {
        return "SignUpCommand[hidden]";
    }
}
