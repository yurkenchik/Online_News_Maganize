package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.stereotype.Service;

/** Shows a signed-in person their own account. */
@Service
public class GetOwnAccount {

    private final AccountRepository accounts;

    public GetOwnAccount(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public AccountView execute(Actor actor) {
        return accounts.findById(actor.accountId()).map(AccountView::of).orElseThrow();
    }
}
