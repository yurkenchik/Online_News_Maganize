package com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.enums.OpenedBy;
import com.onlinenewsmagazine.accounts.domain.error.AccountChangedMeanwhileException;
import com.onlinenewsmagazine.accounts.domain.error.EmailTakenException;
import com.onlinenewsmagazine.accounts.domain.error.SystemAdministratorExistsException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.AccountChange;
import com.onlinenewsmagazine.accounts.domain.vo.Block;
import com.onlinenewsmagazine.accounts.domain.vo.BlockReason;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import com.onlinenewsmagazine.accounts.domain.vo.SignInNumber;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.StatusChange;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Accounts in the PostgreSQL schema "accounts" (NEWS-DEC-63, NEWS-DEC-73). */
public final class AccountRepositoryAdapter implements AccountRepository {

    private static final String ONE_ACCOUNT_PER_EMAIL = "account_email_once";
    private static final String ONE_SYSTEM_ADMINISTRATOR = "account_one_system_administrator";

    private static final String SELECT =
            """
            SELECT id, opened_by, opened_at, version, email, password_hash, roles, administrator_level, status,
                sign_in_number, first_password_offer, block_reason, blocked_at, delete_on
            FROM accounts.account
            """;

    private final JdbcClient jdbcClient;

    public AccountRepositoryAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return jdbcClient
                .sql(SELECT + "WHERE id = :id AND status <> 'DELETED'")
                .param("id", accountId.value())
                .query(AccountRepositoryAdapter::toAccount)
                .optional();
    }

    @Override
    public boolean wasDeleted(AccountId accountId) {
        return jdbcClient
                .sql("SELECT EXISTS (SELECT 1 FROM accounts.account WHERE id = :id AND status = 'DELETED')")
                .param("id", accountId.value())
                .query(Boolean.class)
                .single();
    }

    @Override
    public Optional<Account> findByEmail(EmailAddress email) {
        return jdbcClient
                .sql(SELECT + "WHERE email = :email")
                .param("email", email.value())
                .query(AccountRepositoryAdapter::toAccount)
                .optional();
    }

    @Override
    public List<AccountId> findDueForDeletion(LocalDate today) {
        return jdbcClient
                .sql(
                        "SELECT id FROM accounts.account WHERE status = 'BLOCKED' AND delete_on <= :today ORDER BY delete_on, id")
                .param("today", today)
                .query(UUID.class)
                .list()
                .stream()
                .map(AccountId::new)
                .toList();
    }

    @Override
    public boolean hasSystemAdministrator() {
        return jdbcClient
                .sql("SELECT EXISTS (SELECT 1 FROM accounts.account WHERE administrator_level = 'SYSTEM')")
                .query(Boolean.class)
                .single();
    }

    @Override
    public void save(Account account) {
        try {
            if (account.version() == 0) {
                insert(account);
            } else {
                update(account);
            }
            account.takeChanges().forEach(change -> append(account.id(), change));
        } catch (DuplicateKeyException duplicate) {
            throw refusalOf(duplicate);
        }
    }

    /** Only the two rules held by an index are refusals; any other duplicate is a fault and stays one. */
    private static RuntimeException refusalOf(DuplicateKeyException duplicate) {
        String message = String.valueOf(duplicate.getMessage());
        if (message.contains(ONE_ACCOUNT_PER_EMAIL)) {
            return new EmailTakenException();
        }
        if (message.contains(ONE_SYSTEM_ADMINISTRATOR)) {
            return new SystemAdministratorExistsException();
        }
        return duplicate;
    }

    private void insert(Account account) {
        withState(
                        account,
                        """
                        INSERT INTO accounts.account (id, opened_by, opened_at, version, email, password_hash, roles,
                            administrator_level, status, sign_in_number, first_password_offer, block_reason, blocked_at,
                            delete_on)
                        VALUES (:id, :openedBy, :openedAt, 1, :email, :passwordHash, :roles,
                            :administratorLevel, :status, :signInNumber, :firstPasswordOffer, :blockReason, :blockedAt,
                            :deleteOn)
                        """)
                .param("openedBy", account.openedBy().name())
                .param("openedAt", account.openedAt().atOffset(ZoneOffset.UTC))
                .update();
    }

    private void update(Account account) {
        int saved = withState(
                        account,
                        """
                        UPDATE accounts.account
                        SET version = version + 1, email = :email, password_hash = :passwordHash, roles = :roles,
                            administrator_level = :administratorLevel, status = :status,
                            sign_in_number = :signInNumber, first_password_offer = :firstPasswordOffer,
                            block_reason = :blockReason, blocked_at = :blockedAt, delete_on = :deleteOn
                        WHERE id = :id AND version = :version
                        """)
                .param("version", account.version())
                .update();
        if (saved == 0) {
            throw new AccountChangedMeanwhileException();
        }
    }

    private void append(AccountId accountId, AccountChange change) {
        StatusChange<AccountStatus> status = change.status();
        jdbcClient
                .sql(
                        """
                        INSERT INTO accounts.account_history (account_id, action, actor_id, at, reason,
                            status_before, status_after, roles)
                        VALUES (:accountId, :action, :actorId, :at, :reason, :before, :after, :roles)
                        """)
                .param("accountId", accountId.value())
                .param("action", change.action().name())
                .param("actorId", status.actor().map(AccountId::value).orElse(null), Types.OTHER)
                .param("at", status.at().atOffset(ZoneOffset.UTC))
                .param("reason", status.reason().orElse(null))
                .param("before", status.from().map(Enum::name).orElse(null))
                .param("after", status.to().name())
                .param("roles", RolesColumn.write(change.roles()))
                .update();
    }

    private JdbcClient.StatementSpec withState(Account account, String sql) {
        return jdbcClient
                .sql(sql)
                .param("id", account.id().value())
                .param("email", account.email().map(EmailAddress::value).orElse(null))
                .param(
                        "passwordHash",
                        account.passwordHash().map(PasswordHash::value).orElse(null))
                .param("roles", RolesColumn.write(account.roles()))
                .param(
                        "administratorLevel",
                        account.administratorLevel().map(Enum::name).orElse(null))
                .param("status", account.status().name())
                .param("signInNumber", account.signInNumber().value())
                .param("firstPasswordOffer", account.firstPasswordOffer())
                .param(
                        "blockReason",
                        account.block().map(block -> block.reason().value()).orElse(null))
                .param(
                        "blockedAt",
                        account.block()
                                .map(block -> block.at().atOffset(ZoneOffset.UTC))
                                .orElse(null),
                        Types.TIMESTAMP_WITH_TIMEZONE)
                .param("deleteOn", account.block().map(Block::deleteOn).orElse(null), Types.DATE);
    }

    private static Account toAccount(ResultSet row, int rowNumber) throws SQLException {
        return Account.restore(
                new AccountId(row.getObject("id", UUID.class)),
                OpenedBy.valueOf(row.getString("opened_by")),
                row.getTimestamp("opened_at").toInstant(),
                row.getLong("version"),
                new EmailAddress(row.getString("email")),
                new PasswordHash(row.getString("password_hash")),
                RolesColumn.read(row.getString("roles")),
                Optional.ofNullable(row.getString("administrator_level")).map(AdministratorLevel::valueOf),
                AccountStatus.valueOf(row.getString("status")),
                new SignInNumber(row.getLong("sign_in_number")),
                row.getBoolean("first_password_offer"),
                blockOf(row));
    }

    private static Optional<Block> blockOf(ResultSet row) throws SQLException {
        String reason = row.getString("block_reason");
        return reason == null
                ? Optional.empty()
                : Optional.of(new Block(
                        new BlockReason(reason),
                        row.getTimestamp("blocked_at").toInstant(),
                        row.getObject("delete_on", LocalDate.class)));
    }
}
