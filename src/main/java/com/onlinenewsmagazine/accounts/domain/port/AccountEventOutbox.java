package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.accounts.domain.event.AccountEvent;

/** Appends Accounts' events to its outbox in the same transaction as the change (NEWS-DEC-64). */
public interface AccountEventOutbox {

    void append(AccountEvent event);
}
