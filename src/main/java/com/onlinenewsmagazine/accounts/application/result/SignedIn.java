package com.onlinenewsmagazine.accounts.application.result;

/** A signed-in person and the token their browser keeps. */
public record SignedIn(AccountView account, String token) {

    @Override
    public String toString() {
        return "SignedIn[" + account.accountId() + "]";
    }
}
