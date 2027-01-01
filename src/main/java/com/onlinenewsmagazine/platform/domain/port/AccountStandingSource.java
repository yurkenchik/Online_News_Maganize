package com.onlinenewsmagazine.platform.domain.port;

import com.onlinenewsmagazine.platform.domain.vo.AccountStanding;
import com.onlinenewsmagazine.shared.AccountId;
import java.util.Optional;

/**
 * SPI: the edge check's view of a person, implemented by the module that owns accounts, so platform depends on
 * no context (NEWS-DEC-62, NEWS-DEC-67). Empty when the account was deleted or never existed.
 */
public interface AccountStandingSource {

    Optional<AccountStanding> standingOf(AccountId accountId);
}
