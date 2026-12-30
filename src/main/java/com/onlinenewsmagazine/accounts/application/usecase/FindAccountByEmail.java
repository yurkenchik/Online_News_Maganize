package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.stereotype.Service;

/** An Administrator knows a person by their email; roles and blocks need the account ID. */
@Service
public class FindAccountByEmail {

    private final AccountRepository accounts;

    public FindAccountByEmail(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public AccountView execute(String email, Actor actor) {
        Account.requireAdministrator(actor);
        return accounts.findByEmail(new EmailAddress(email))
                .map(AccountView::of)
                .orElseThrow(AccountNotFoundException::new);
    }
}
