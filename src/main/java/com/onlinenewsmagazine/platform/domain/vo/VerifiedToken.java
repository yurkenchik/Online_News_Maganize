package com.onlinenewsmagazine.platform.domain.vo;

import com.onlinenewsmagazine.shared.AccountId;

/** What a genuine token says: who the person is, and the sign-in number it was issued under (ACC-DEC-25). */
public record VerifiedToken(AccountId accountId, long signInNumber) {}
