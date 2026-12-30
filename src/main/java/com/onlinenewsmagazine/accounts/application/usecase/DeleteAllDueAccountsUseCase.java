package com.onlinenewsmagazine.accounts.application.usecase;

import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.OperationLog;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * ACC-BR-10: deletes every blocked account whose due day has come, those of missed days included (ACC-DEC-30). Each
 * goes in a transaction of its own, so one failure doesn't stop the others; it is found again at the next run.
 */
@Service
public class DeleteAllDueAccountsUseCase {

    private final AccountRepository accountRepository;
    private final DeleteDueAccountUseCase deleteDueAccountUseCase;
    private final OperationLog operationLog;
    private final Clock clock;

    public DeleteAllDueAccountsUseCase(
            AccountRepository accountRepository,
            DeleteDueAccountUseCase deleteDueAccountUseCase,
            OperationLog operationLog,
            Clock clock) {
        this.accountRepository = accountRepository;
        this.deleteDueAccountUseCase = deleteDueAccountUseCase;
        this.operationLog = operationLog;
        this.clock = clock;
    }

    public void execute() {
        accountRepository.findDueForDeletion(LocalDate.now(clock)).forEach(this::delete);
    }

    private void delete(AccountId accountId) {
        try {
            deleteDueAccountUseCase.execute(accountId);
            operationLog.info("Blocked account deleted on its due day", Map.of("accountId", accountId.value()));
        } catch (RuntimeException failure) {
            operationLog.error(
                    "A due account could not be deleted",
                    Map.of("accountId", accountId.value(), "failure", String.valueOf(failure.getMessage())));
        }
    }
}
