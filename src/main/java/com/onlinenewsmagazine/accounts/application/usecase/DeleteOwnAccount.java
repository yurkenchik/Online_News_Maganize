package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ACC-BR-09: a person ends their own account for good; it acts on nobody else's. */
@Service
public class DeleteOwnAccount {

    private final AccountRepository accounts;

    public DeleteOwnAccount(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public void execute(Actor actor) {
        Account account = accounts.findById(actor.accountId()).orElseThrow(AccountNotFoundException::new);
        account.deleteByHolder();
        accounts.save(account);
    }
}
