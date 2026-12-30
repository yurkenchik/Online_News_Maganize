package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.accounts.domain.event.AccountEvent;

/** Tells the rest of the magazine what happened to an account, once the change is saved (NEWS-DEC-75). */
public interface AccountEvents {

    void raise(AccountEvent event);
}
