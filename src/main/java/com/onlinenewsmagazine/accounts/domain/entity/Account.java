package com.onlinenewsmagazine.accounts.domain.entity;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.enums.OpenedBy;
import com.onlinenewsmagazine.accounts.domain.error.AlreadyBlockedException;
import com.onlinenewsmagazine.accounts.domain.error.NotAllowedException;
import com.onlinenewsmagazine.accounts.domain.error.RolesNotValidException;
import com.onlinenewsmagazine.accounts.domain.error.SignedUpNeverStaffException;
import com.onlinenewsmagazine.accounts.domain.event.AccountCreated;
import com.onlinenewsmagazine.accounts.domain.event.AccountDeleted;
import com.onlinenewsmagazine.accounts.domain.event.AccountEvent;
import com.onlinenewsmagazine.accounts.domain.vo.Block;
import com.onlinenewsmagazine.accounts.domain.vo.BlockReason;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** One person's account: the aggregate root that guards every rule about it (ARCHITECTURE.md §2.1). */
public final class Account {

    private static final Set<Role> CONTENT_ROLES = Set.of(Role.AUTHOR, Role.EDITOR);

    private final AccountId id;
    private final OpenedBy openedBy;
    private final Instant openedAt;
    private final long version;
    private Optional<EmailAddress> email;
    private Optional<PasswordHash> passwordHash;
    private Set<Role> roles;
    private Optional<AdministratorLevel> administratorLevel;
    private AccountStatus status;
    private long signInNumber;
    private boolean firstPasswordOffer;
    private Optional<Block> block;
    private final List<AccountEvent> events = new ArrayList<>();

    private Account(
            AccountId id,
            OpenedBy openedBy,
            Instant openedAt,
            long version,
            EmailAddress email,
            PasswordHash passwordHash,
            Set<Role> roles,
            Optional<AdministratorLevel> administratorLevel,
            AccountStatus status,
            long signInNumber,
            boolean firstPasswordOffer,
            Optional<Block> block) {
        this.id = id;
        this.openedBy = openedBy;
        this.openedAt = openedAt;
        this.version = version;
        this.email = Optional.of(email);
        this.passwordHash = Optional.of(passwordHash);
        this.roles = Set.copyOf(roles);
        this.administratorLevel = administratorLevel;
        this.status = status;
        this.signInNumber = signInNumber;
        this.firstPasswordOffer = firstPasswordOffer;
        this.block = block;
    }

    /** ACC-BR-01: whoever signs up is a Reader, whatever else they asked for. */
    public static Account signUp(AccountId id, EmailAddress email, PasswordHash passwordHash, Instant now) {
        return open(id, OpenedBy.SIGN_UP, now, email, passwordHash, Set.of(Role.READER), Optional.empty());
    }

    /** ACC-BR-05: an Administrator opens a staff account; the caller has already asked requireMayGive. */
    public static Account createStaff(
            AccountId id, EmailAddress email, PasswordHash passwordHash, Set<Role> roles, Instant now) {
        requireStaffRoles(roles);
        return open(id, OpenedBy.ADMINISTRATOR, now, email, passwordHash, roles, levelFor(roles));
    }

    /** ACC-FR-02: only the seeder opens an account this way, never the running magazine. */
    public static Account seedSystemAdministrator(
            AccountId id, EmailAddress email, PasswordHash passwordHash, Instant now) {
        return open(
                id,
                OpenedBy.SEEDER,
                now,
                email,
                passwordHash,
                Set.of(Role.ADMINISTRATOR),
                Optional.of(AdministratorLevel.SYSTEM));
    }

    private static Account open(
            AccountId id,
            OpenedBy openedBy,
            Instant now,
            EmailAddress email,
            PasswordHash passwordHash,
            Set<Role> roles,
            Optional<AdministratorLevel> level) {
        Account account = new Account(
                id,
                openedBy,
                now,
                0,
                email,
                passwordHash,
                roles,
                level,
                AccountStatus.ACTIVE,
                1,
                openedBy == OpenedBy.ADMINISTRATOR,
                Optional.empty());
        account.events.add(new AccountCreated(id, account.roles, now));
        return account;
    }

    /** Rebuilds a saved account; nothing happens to it. */
    public static Account restore(
            AccountId id,
            OpenedBy openedBy,
            Instant openedAt,
            long version,
            EmailAddress email,
            PasswordHash passwordHash,
            Set<Role> roles,
            Optional<AdministratorLevel> administratorLevel,
            AccountStatus status,
            long signInNumber,
            boolean firstPasswordOffer,
            Optional<Block> block) {
        return new Account(
                id,
                openedBy,
                openedAt,
                version,
                email,
                passwordHash,
                roles,
                administratorLevel,
                status,
                signInNumber,
                firstPasswordOffer,
                block);
    }

    /** Any Administrator hands out Author and Editor; only a System Administrator hands out Administrator. */
    public static void requireMayGive(Actor actor, Set<Role> roles) {
        requireAdministrator(actor);
        if (roles.contains(Role.ADMINISTRATOR) && !isSystemAdministrator(actor)) {
            throw new NotAllowedException();
        }
    }

    public static void requireAdministrator(Actor actor) {
        if (!actor.roles().contains(Role.ADMINISTRATOR)) {
            throw new NotAllowedException();
        }
    }

    public static void requireStaffRoles(Set<Role> roles) {
        if (roles.stream().allMatch(role -> role == Role.READER)) {
            throw new RolesNotValidException("Choose at least one staff role: Author, Editor or Administrator.");
        }
        requireHeldTogether(roles);
    }

    /** ACC-DEC-25: the sign-in number goes up with the password, so every older token is refused. */
    public void changePassword(PasswordHash newPassword) {
        passwordHash = Optional.of(newPassword);
        signInNumber++;
        firstPasswordOffer = false;
    }

    /** ACC-BR-06: the other answer to the offer is a new password. */
    public void keepFirstPassword() {
        firstPasswordOffer = false;
    }

    /** Sets exactly these roles, for an Administrator allowed to govern this person. */
    public void setRoles(Set<Role> wanted, Actor actor) {
        requireGovernedBy(actor);
        requireMayGive(actor, wanted);
        requireNotBlocked();
        if (openedBy == OpenedBy.SIGN_UP && wanted.stream().anyMatch(role -> role != Role.READER)) {
            throw new SignedUpNeverStaffException();
        }
        // Old and new together, so Administrator is never given while Author or Editor is still held.
        Set<Role> both = EnumSet.noneOf(Role.class);
        both.addAll(roles);
        both.addAll(wanted);
        requireHeldTogether(both);
        roles = Set.copyOf(wanted);
        administratorLevel = levelFor(wanted);
    }

    /** ACC-DEC-15: a block is final; its reason is all the person sees until the account is deleted. */
    public void block(String reason, Actor actor, Instant now) {
        requireGovernedBy(actor);
        requireNotBlocked();
        block = Optional.of(Block.startingAt(now, new BlockReason(reason)));
        become(AccountStatus.BLOCKED);
    }

    /** ACC-BR-10: the system deletes a blocked account on its due day, and no other. */
    public void deleteWhenDue(Instant now) {
        LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
        if (block.filter(current -> current.isDueOn(today)).isEmpty()) {
            throw new IllegalStateException("Account " + id.value() + " is not due for deletion");
        }
        delete(now);
    }

    /** ACC-BR-09: the holder's own wish; a System Administrator is managed only outside the application. */
    public void deleteByHolder(Instant now) {
        if (isSystemAdministrator()) {
            throw new NotAllowedException();
        }
        requireNotBlocked();
        delete(now);
    }

    /** ACC-DEC-21: the email and the password are erased at once; only the ID is remembered. */
    private void delete(Instant now) {
        become(AccountStatus.DELETED);
        email = Optional.empty();
        passwordHash = Optional.empty();
        firstPasswordOffer = false;
        events.add(new AccountDeleted(id, now));
    }

    private void become(AccountStatus next) {
        if (!status.mayBecome(next)) {
            throw new IllegalStateException("An account that is " + status + " can't become " + next);
        }
        status = next;
    }

    private void requireNotBlocked() {
        if (status == AccountStatus.BLOCKED) {
            throw new AlreadyBlockedException();
        }
    }

    /** NEWS-DEC-47: nobody governs a System Administrator here, and only one of them governs an Administrator. */
    private void requireGovernedBy(Actor actor) {
        requireAdministrator(actor);
        if (isSystemAdministrator() || (administratorLevel.isPresent() && !isSystemAdministrator(actor))) {
            throw new NotAllowedException();
        }
    }

    private static void requireHeldTogether(Set<Role> roles) {
        if (roles.contains(Role.ADMINISTRATOR) && !Collections.disjoint(roles, CONTENT_ROLES)) {
            throw new RolesNotValidException("An Administrator can't also be an Author or an Editor.");
        }
    }

    private static Optional<AdministratorLevel> levelFor(Set<Role> roles) {
        return roles.contains(Role.ADMINISTRATOR) ? Optional.of(AdministratorLevel.HUMAN) : Optional.empty();
    }

    private boolean isSystemAdministrator() {
        return administratorLevel.equals(Optional.of(AdministratorLevel.SYSTEM));
    }

    private static boolean isSystemAdministrator(Actor actor) {
        return actor.administratorLevel().equals(Optional.of(AdministratorLevel.SYSTEM));
    }

    /** What happened to the account and is still to be announced; each event is handed out once. */
    public List<AccountEvent> takeEvents() {
        List<AccountEvent> taken = List.copyOf(events);
        events.clear();
        return taken;
    }

    public AccountId id() {
        return id;
    }

    public OpenedBy openedBy() {
        return openedBy;
    }

    public Instant openedAt() {
        return openedAt;
    }

    /** How often the account was saved before; 0 for one that is new. */
    public long version() {
        return version;
    }

    /** Empty once the account is deleted. */
    public Optional<EmailAddress> email() {
        return email;
    }

    /** Empty once the account is deleted. */
    public Optional<PasswordHash> passwordHash() {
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

    /** Whether a staff member still has to answer the offer to replace the password they were given. */
    public boolean firstPasswordOffer() {
        return firstPasswordOffer;
    }

    public Optional<Block> block() {
        return block;
    }

    public long signInNumber() {
        return signInNumber;
    }
}
