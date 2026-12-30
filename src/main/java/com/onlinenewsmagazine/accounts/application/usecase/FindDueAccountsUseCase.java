package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/** The blocked accounts whose due day has come, those of missed days included (ACC-DEC-30). */
@Service
public class FindDueAccountsUseCase {

    private final AccountRepository accounts;
    private final Clock clock;

    public FindDueAccountsUseCase(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    public List<AccountId> execute() {
        return accounts.findDueForDeletion(LocalDate.now(clock));
    }
}
