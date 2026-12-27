package com.onlinenewsmagazine.accounts.presentation;

/** The email and password a person typed; it never shows itself in a log. */
record Credentials(String email, String password) {

    @Override
    public String toString() {
        return "Credentials[hidden]";
    }
}
