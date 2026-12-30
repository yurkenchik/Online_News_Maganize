package com.onlinenewsmagazine.accounts.domain.enums;

/** What can happen to an account; each time, one history record is kept. */
public enum AccountAction {
    OPENED,
    PASSWORD_CHANGED,
    FIRST_PASSWORD_KEPT,
    ROLES_CHANGED,
    BLOCKED,
    DELETED
}
