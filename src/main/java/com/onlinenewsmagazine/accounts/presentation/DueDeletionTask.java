package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.usecase.DeleteDueAccount;
import com.onlinenewsmagazine.accounts.application.usecase.FindDueAccounts;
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

    private final FindDueAccounts findDueAccounts;
    private final DeleteDueAccount deleteDueAccount;
    private final OperationLog log;

    DueDeletionTask(FindDueAccounts findDueAccounts, DeleteDueAccount deleteDueAccount, OperationLog log) {
        this.findDueAccounts = findDueAccounts;
        this.deleteDueAccount = deleteDueAccount;
        this.log = log;
    }

    @Scheduled(cron = "${magazine.accounts.deletion-schedule}", zone = "UTC")
    @EventListener(ApplicationReadyEvent.class)
    public void deleteDueAccounts() {
        findDueAccounts.execute().forEach(this::delete);
    }

    /** One failure doesn't stop the others; the account is found again at the next run. */
    private void delete(AccountId accountId) {
        try {
            deleteDueAccount.execute(accountId);
            log.info("Blocked account deleted on its due day", Map.of("accountId", accountId.value()));
        } catch (RuntimeException failure) {
            log.error(
                    "A due account could not be deleted",
                    Map.of("accountId", accountId.value(), "failure", String.valueOf(failure.getMessage())));
        }
    }
}
