package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.command.FindAccountByEmailQuery;
import com.onlinenewsmagazine.accounts.application.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import org.springframework.stereotype.Service;

/** An Administrator knows a person by their email; roles and blocks need the account ID. */
@Service
public class FindAccountByEmailUseCase {

    private final AccountRepository accountRepository;

    public FindAccountByEmailUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountView execute(FindAccountByEmailQuery query) {
        Account.requireAdministrator(query.actor());
        return accountRepository
                .findByEmail(new EmailAddress(query.email()))
                .map(AccountView::of)
                .orElseThrow(AccountNotFoundException::new);
    }
}
