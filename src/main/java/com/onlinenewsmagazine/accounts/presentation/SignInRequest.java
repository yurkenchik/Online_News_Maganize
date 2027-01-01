package com.onlinenewsmagazine.accounts.presentation;

/** The email and password a person typed to sign in; it never shows itself in a log. */
record SignInRequest(String email, String password) {

    @Override
    public String toString() {
        return "SignInRequest[hidden]";
    }
}
