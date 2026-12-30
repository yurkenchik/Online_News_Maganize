package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.error.AccountNotFoundException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.Role;
import java.time.Clock;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** An Administrator decides which roles a staff member holds. */
@Service
public class SetRoles {

    private final AccountRepository accounts;
    private final Clock clock;

    public SetRoles(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public AccountView execute(AccountId accountId, Set<Role> roles, Actor actor) {
        Account.requireAdministrator(actor);
        Account account = accounts.findById(accountId).orElseThrow(AccountNotFoundException::new);
        account.setRoles(roles, actor, clock.instant());
        accounts.save(account);
        return AccountView.of(account);
    }
}
