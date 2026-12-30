package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.FindAccountByEmailQuery;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import org.springframework.stereotype.Service;

/** An Administrator knows a person by their email; roles and blocks need the account ID. */
@Service
public class FindAccountByEmailUseCase {

    private final AccountRepository accounts;

    public FindAccountByEmailUseCase(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public AccountView execute(FindAccountByEmailQuery query) {
        Account.requireAdministrator(query.actor());
        return accounts.findByEmail(new EmailAddress(query.email()))
                .map(AccountView::of)
                .orElseThrow(AccountNotFoundException::new);
    }
}
