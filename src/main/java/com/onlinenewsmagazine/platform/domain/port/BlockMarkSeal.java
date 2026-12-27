package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/** Protects the browser's block mark against tampering, so nobody can write one for another person (ACC-DEC-29). */
public interface BlockMarkSeal {

    String seal(AccountId accountId);

    Optional<AccountId> open(String mark);
}
