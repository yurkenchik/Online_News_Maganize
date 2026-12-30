package com.onlinenewsmagazine.accounts.domain.entity;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

/** One person's account: the aggregate root that guards every rule about it (ARCHITECTURE.md §2.1). */
public final class Account {

    private final AccountId id;
    private final EmailAddress email;
    private final PasswordHash passwordHash;
    private final Set<Role> roles;
    private final Optional<AdministratorLevel> administratorLevel;
    private final AccountStatus status;
    private final long signInNumber;
    private final Instant openedAt;
    private final long version;

    private Account(
            AccountId id,
            EmailAddress email,
            PasswordHash passwordHash,
            Set<Role> roles,
            Optional<AdministratorLevel> administratorLevel,
            AccountStatus status,
            long signInNumber,
            Instant openedAt,
            long version) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.roles = Set.copyOf(roles);
        this.administratorLevel = administratorLevel;
        this.status = status;
        this.signInNumber = signInNumber;
        this.openedAt = openedAt;
        this.version = version;
    }

    /** ACC-BR-01: whoever signs up is a Reader, whatever else they asked for. */
    public static Account signUp(AccountId id, EmailAddress email, PasswordHash passwordHash, Instant now) {
        return new Account(
                id, email, passwordHash, Set.of(Role.READER), Optional.empty(), AccountStatus.ACTIVE, 1, now, 0);
    }

    /** ACC-FR-02: only the seeder opens an account this way, never the running magazine. */
    public static Account seedSystemAdministrator(
            AccountId id, EmailAddress email, PasswordHash passwordHash, Instant now) {
        return new Account(
                id,
                email,
                passwordHash,
                Set.of(Role.ADMINISTRATOR),
                Optional.of(AdministratorLevel.SYSTEM),
                AccountStatus.ACTIVE,
                1,
                now,
                0);
    }

    /** Rebuilds a saved account; nothing happens to it. */
    public static Account restore(
            AccountId id,
            EmailAddress email,
            PasswordHash passwordHash,
            Set<Role> roles,
            Optional<AdministratorLevel> administratorLevel,
            AccountStatus status,
            long signInNumber,
            Instant openedAt,
            long version) {
        return new Account(id, email, passwordHash, roles, administratorLevel, status, signInNumber, openedAt, version);
    }

    public AccountId id() {
        return id;
    }

    public EmailAddress email() {
        return email;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public Set<Role> roles() {
        return roles;
    }

    public Optional<AdministratorLevel> administratorLevel() {
        return administratorLevel;
    }

    public AccountStatus status() {
        return status;
    }

    public long signInNumber() {
        return signInNumber;
    }

    public Instant openedAt() {
        return openedAt;
    }

    public long version() {
        return version;
    }
}
