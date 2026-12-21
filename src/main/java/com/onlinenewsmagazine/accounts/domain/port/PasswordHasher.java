package com.onlinenewsmagazine.accounts.domain.port;

/** Hashes and checks passwords; the algorithm is chosen in feature/accounts (PARK-001 of infra/system-architecture). */
public interface PasswordHasher {

    String hash(char[] password);

    boolean matches(char[] password, String hash);
}
