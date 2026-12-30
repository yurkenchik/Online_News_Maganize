package com.onlinenewsmagazine.accounts.application.error;

import com.onlinenewsmagazine.accounts.domain.vo.BlockReason;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** A blocked person signs in: all they get is the reason. The edge check answers with the same code. */
public final class BlockedException extends DomainException {

    private final transient AccountId accountId;

    public BlockedException(AccountId accountId, BlockReason reason) {
        super("blocked", ErrorKind.NOT_ALLOWED, reason.value());
        this.accountId = accountId;
    }

    public AccountId accountId() {
        return accountId;
    }
}
