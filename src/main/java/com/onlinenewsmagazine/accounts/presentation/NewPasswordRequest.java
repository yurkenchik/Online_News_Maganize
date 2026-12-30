package com.onlinenewsmagazine.accounts.presentation;

/** The password a person chose for their own account; it never shows itself in a log. */
record NewPasswordRequest(String newPassword) {

    @Override
    public String toString() {
        return "NewPasswordRequest[hidden]";
    }
}
