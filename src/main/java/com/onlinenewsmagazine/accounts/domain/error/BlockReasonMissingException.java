package com.onlinenewsmagazine.accounts.domain.error;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;

/** A block always carries a reason. */
public final class BlockReasonMissingException extends DomainException {

    public BlockReasonMissingException() {
        super(
                "accounts.block-reason-missing",
                ErrorKind.NOT_VALID,
                "Give the reason for the block; the person will see it.");
    }
}
