package com.onlinenewsmagazine.accounts.presentation;

/** What a Visitor typed to open an account; it never shows itself in a log. */
record SignUpRequest(String email, String password) {

    @Override
    public String toString() {
        return "SignUpRequest[hidden]";
    }
}
