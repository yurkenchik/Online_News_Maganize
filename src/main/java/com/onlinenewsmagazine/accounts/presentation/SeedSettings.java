package com.onlinenewsmagazine.accounts.presentation;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The first System Administrator's details, from the operator's environment only. */
@ConfigurationProperties("magazine.seed")
record SeedSettings(String email, String password) {

    @Override
    public String toString() {
        return "SeedSettings[hidden]";
    }
}
