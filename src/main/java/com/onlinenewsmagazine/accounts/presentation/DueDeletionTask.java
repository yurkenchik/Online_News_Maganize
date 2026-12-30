package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.usecase.DeleteDueAccountUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.FindDueAccountsUseCase;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.OperationLog;
import java.util.Map;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Every day, and when the server starts, deletes the blocked accounts that are due (ACC-DEC-30). */
@Component
@Profile("!seed")
@EnableScheduling
class DueDeletionTask {

    private final FindDueAccountsUseCase findDueAccountsUseCase;
    private final DeleteDueAccountUseCase deleteDueAccountUseCase;
    private final OperationLog log;

    DueDeletionTask(
            FindDueAccountsUseCase findDueAccountsUseCase,
            DeleteDueAccountUseCase deleteDueAccountUseCase,
            OperationLog log) {
        this.findDueAccountsUseCase = findDueAccountsUseCase;
        this.deleteDueAccountUseCase = deleteDueAccountUseCase;
        this.log = log;
    }

    @Scheduled(cron = "${magazine.accounts.deletion-schedule}", zone = "UTC")
    @EventListener(ApplicationReadyEvent.class)
    public void deleteDueAccounts() {
        findDueAccountsUseCase.execute().forEach(this::delete);
    }

    /** One failure doesn't stop the others; the account is found again at the next run. */
    private void delete(AccountId accountId) {
        try {
            deleteDueAccountUseCase.execute(accountId);
            log.info("Blocked account deleted on its due day", Map.of("accountId", accountId.value()));
        } catch (RuntimeException failure) {
            log.error(
                    "A due account could not be deleted",
                    Map.of("accountId", accountId.value(), "failure", String.valueOf(failure.getMessage())));
        }
    }
}
