package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.shared.AccountId;
import java.time.Instant;

/** Plans the deletion of a blocked account in the same transaction as the block (ACC-DEC-15). */
public interface AccountDeletionSchedule {

    void deleteAt(AccountId accountId, Instant dueAt);
}
