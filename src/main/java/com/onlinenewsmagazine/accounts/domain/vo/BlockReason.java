package com.onlinenewsmagazine.accounts.domain.vo;

import com.onlinenewsmagazine.accounts.domain.error.BlockReasonMissingException;

/** Why a person was blocked; it is the only thing they still see, so it is never empty (NEWS-DEC-55). */
public record BlockReason(String value) {

    public BlockReason {
        if (value == null || value.isBlank()) {
            throw new BlockReasonMissingException();
        }
        value = value.strip();
    }
}
