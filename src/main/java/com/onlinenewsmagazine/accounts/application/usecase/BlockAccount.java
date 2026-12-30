package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** An Administrator blocks a person for a reason; the due day of the deletion is saved with the block. */
@Service
public class BlockAccount {

    private final AccountRepository accounts;
    private final Clock clock;

    public BlockAccount(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public void execute(AccountId accountId, String reason, Actor actor) {
        Account.requireAdministrator(actor);
        Account account = accounts.findById(accountId).orElseThrow(AccountNotFoundException::new);
        account.block(reason, actor, clock.instant());
        accounts.save(account);
    }
}
