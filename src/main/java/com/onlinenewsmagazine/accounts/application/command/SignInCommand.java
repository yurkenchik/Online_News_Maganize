package com.onlinenewsmagazine.accounts.application.command;

/** What a person gives to be recognised; it never shows itself in a log. */
public record SignInCommand(String email, String password) {

    @Override
    public String toString() {
        return "SignInCommand[hidden]";
    }
}
