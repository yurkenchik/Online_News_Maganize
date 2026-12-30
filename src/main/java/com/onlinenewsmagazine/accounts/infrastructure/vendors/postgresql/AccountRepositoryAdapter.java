package com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql;

import com.onlinenewsmagazine.accounts.domain.entity.Account;
import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.accounts.domain.enums.OpenedBy;
import com.onlinenewsmagazine.accounts.domain.error.AccountChangedMeanwhileException;
import com.onlinenewsmagazine.accounts.domain.error.EmailTakenException;
import com.onlinenewsmagazine.accounts.domain.error.SystemAdministratorExistsException;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.domain.vo.EmailAddress;
import com.onlinenewsmagazine.accounts.domain.vo.PasswordHash;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import com.onlinenewsmagazine.shared.Role;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Accounts in the PostgreSQL schema "accounts" (NEWS-DEC-63, NEWS-DEC-73). */
public final class AccountRepositoryAdapter implements AccountRepository {

    private static final String SELECT =
            """
            SELECT id, opened_by, opened_at, version, email, password_hash, roles, administrator_level, status,
                sign_in_number, first_password_offer
            FROM accounts.account
            """;

    private final JdbcClient database;

    public AccountRepositoryAdapter(JdbcClient database) {
        this.database = database;
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return database.sql(SELECT + "WHERE id = :id")
                .param("id", accountId.value())
                .query(AccountRepositoryAdapter::toAccount)
                .optional();
    }

    @Override
    public Optional<Account> findByEmail(EmailAddress email) {
        return database.sql(SELECT + "WHERE email = :email")
                .param("email", email.value())
                .query(AccountRepositoryAdapter::toAccount)
                .optional();
    }

    @Override
    public boolean hasSystemAdministrator() {
        return database.sql("SELECT EXISTS (SELECT 1 FROM accounts.account WHERE administrator_level = 'SYSTEM')")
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
        } catch (DuplicateKeyException duplicate) {
            throw String.valueOf(duplicate.getMessage()).contains("account_one_system_administrator")
                    ? new SystemAdministratorExistsException()
                    : new EmailTakenException();
        }
    }

    private void insert(Account account) {
        withState(
                        account,
                        """
                        INSERT INTO accounts.account (id, opened_by, opened_at, version, email, password_hash, roles,
                            administrator_level, status, sign_in_number, first_password_offer)
                        VALUES (:id, :openedBy, :openedAt, 1, :email, :passwordHash, :roles,
                            :administratorLevel, :status, :signInNumber, :firstPasswordOffer)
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
                            sign_in_number = :signInNumber, first_password_offer = :firstPasswordOffer
                        WHERE id = :id AND version = :version
                        """)
                .param("version", account.version())
                .update();
        if (saved == 0) {
            throw new AccountChangedMeanwhileException();
        }
    }

    private JdbcClient.StatementSpec withState(Account account, String sql) {
        return database.sql(sql)
                .param("id", account.id().value())
                .param("email", account.email().value())
                .param("passwordHash", account.passwordHash().value())
                .param(
                        "roles",
                        account.roles().stream().map(Role::name).sorted().collect(Collectors.joining(",")))
                .param(
                        "administratorLevel",
                        account.administratorLevel().map(Enum::name).orElse(null))
                .param("status", account.status().name())
                .param("signInNumber", account.signInNumber())
                .param("firstPasswordOffer", account.firstPasswordOffer());
    }

    private static Account toAccount(ResultSet row, int rowNumber) throws SQLException {
        return Account.restore(
                new AccountId(row.getObject("id", UUID.class)),
                OpenedBy.valueOf(row.getString("opened_by")),
                row.getTimestamp("opened_at").toInstant(),
                row.getLong("version"),
                new EmailAddress(row.getString("email")),
                new PasswordHash(row.getString("password_hash")),
                rolesOf(row.getString("roles")),
                Optional.ofNullable(row.getString("administrator_level")).map(AdministratorLevel::valueOf),
                AccountStatus.valueOf(row.getString("status")),
                row.getLong("sign_in_number"),
                row.getBoolean("first_password_offer"));
    }

    private static Set<Role> rolesOf(String joined) {
        return Arrays.stream(joined.split(","))
                .filter(name -> !name.isEmpty())
                .map(Role::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}
