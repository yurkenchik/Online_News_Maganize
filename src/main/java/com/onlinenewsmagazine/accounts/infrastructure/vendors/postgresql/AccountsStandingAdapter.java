package com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql;

import com.onlinenewsmagazine.accounts.domain.enums.AccountStatus;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.vo.AccountStanding;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.AdministratorLevel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Answers the edge check from the current state of the account, never from memory (NEWS-DEC-62). It runs on every
 * request, so it reads only what the check needs, never the email or the password hash (ARC-081).
 */
public final class AccountsStandingAdapter implements AccountStandingSource {

    private final JdbcClient jdbcClient;

    public AccountsStandingAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<AccountStanding> standingOf(AccountId accountId) {
        return jdbcClient
                .sql(
                        """
                        SELECT id, status, block_reason, roles, sign_in_number, administrator_level
                        FROM accounts.account
                        WHERE id = :id AND status <> 'DELETED'
                        """)
                .param("id", accountId.value())
                .query(AccountsStandingAdapter::toStanding)
                .optional();
    }

    private static AccountStanding toStanding(ResultSet row, int rowNumber) throws SQLException {
        return new AccountStanding(
                new AccountId(row.getObject("id", UUID.class)),
                AccountStatus.valueOf(row.getString("status")) == AccountStatus.BLOCKED,
                Optional.ofNullable(row.getString("block_reason")),
                RolesColumn.read(row.getString("roles")),
                row.getLong("sign_in_number"),
                Optional.ofNullable(row.getString("administrator_level")).map(AdministratorLevel::valueOf));
    }
}
