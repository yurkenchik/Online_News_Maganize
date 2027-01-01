package com.onlinenewsmagazine.accounts.infrastructure.vendors.bouncycastle;

import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.vo.NewPassword;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

/** Argon2id with the OWASP minimum; each hash holds its own salt and settings (ACC-DEC-27). */
public final class Argon2PasswordHasher implements PasswordHasher {

    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final int LANES = 1;
    private static final int MEMORY_KIB = 19 * 1024;
    private static final int PASSES = 2;

    private final Argon2PasswordEncoder argon2PasswordEncoder =
            new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, LANES, MEMORY_KIB, PASSES);

    @Override
    public PasswordHash hash(NewPassword password) {
        return new PasswordHash(argon2PasswordEncoder.encode(password.value()));
    }

    @Override
    public boolean matches(String candidate, PasswordHash hash) {
        return candidate != null && argon2PasswordEncoder.matches(candidate, hash.value());
    }
}
