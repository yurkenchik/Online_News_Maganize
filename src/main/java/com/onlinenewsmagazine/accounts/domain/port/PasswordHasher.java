package com.onlinenewsmagazine.accounts.domain.port;

/** Hashes and checks passwords; the hash carries its own salt and settings (ACC-DEC-27). */
public interface PasswordHasher {

    String hash(char[] password);

    boolean matches(char[] password, String hash);
}
