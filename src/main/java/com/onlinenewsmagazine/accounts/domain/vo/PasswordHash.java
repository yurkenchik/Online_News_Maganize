package com.onlinenewsmagazine.accounts.domain.vo;

/** What is kept instead of a password: it can check one, never give it back. */
public record PasswordHash(String value) {

    @Override
    public String toString() {
        return "PasswordHash[hidden]";
    }
}
