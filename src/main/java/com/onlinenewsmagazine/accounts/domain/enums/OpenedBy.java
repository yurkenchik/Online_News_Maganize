package com.onlinenewsmagazine.accounts.domain.enums;

/** How an account came to exist; a signed-up account never becomes staff (NEWS-DEC-58). */
public enum OpenedBy {
    SIGN_UP,
    ADMINISTRATOR,
    SEEDER
}
