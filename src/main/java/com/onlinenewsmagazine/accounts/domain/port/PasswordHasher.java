package com.onlinenewsmagazine.accounts.domain.port;

import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;

/** Hashes and checks passwords; the hash carries its own salt and settings (ACC-DEC-27). */
public interface PasswordHasher {

    PasswordHash hash(NewPassword password);

    boolean matches(String candidate, PasswordHash hash);
}
