package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.stereotype.Service;

/** Shows a signed-in person their own account. */
@Service
public class GetOwnAccountUseCase {

    private final AccountRepository accountRepository;

    public GetOwnAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountView execute(Actor actor) {
        return accountRepository
                .findById(actor.accountId())
                .map(AccountView::of)
                .orElseThrow();
    }
}
