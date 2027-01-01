package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.usecase.DeleteAllDueAccountsUseCase;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Every day, and when the server starts, has the blocked accounts that are due deleted (ACC-DEC-30). */
@Component
@Profile("!seed")
@EnableScheduling
class DueDeletionTask {

    private final DeleteAllDueAccountsUseCase deleteAllDueAccountsUseCase;

    DueDeletionTask(DeleteAllDueAccountsUseCase deleteAllDueAccountsUseCase) {
        this.deleteAllDueAccountsUseCase = deleteAllDueAccountsUseCase;
    }

    @Scheduled(cron = "${magazine.accounts.deletion-schedule}", zone = "UTC")
    @EventListener(ApplicationReadyEvent.class)
    public void deleteDueAccounts() {
        deleteAllDueAccountsUseCase.execute();
    }
}
