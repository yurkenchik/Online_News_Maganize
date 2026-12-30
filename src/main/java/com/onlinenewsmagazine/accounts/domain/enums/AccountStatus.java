package com.onlinenewsmagazine.accounts.domain.enums;

/**
 * The life of an account: active, then blocked or deleted; blocked, then deleted; never back (ACC-DEC-15). A
 * deleted account is only an ID that is remembered (ACC-DEC-21).
 */
public enum AccountStatus {
    ACTIVE {
        @Override
        public boolean mayBecome(AccountStatus next) {
            return next == BLOCKED || next == DELETED;
        }
    },
    BLOCKED {
        @Override
        public boolean mayBecome(AccountStatus next) {
            return next == DELETED;
        }
    },
    DELETED {
        @Override
        public boolean mayBecome(AccountStatus next) {
            return false;
        }
    };

    public abstract boolean mayBecome(AccountStatus next);
}
