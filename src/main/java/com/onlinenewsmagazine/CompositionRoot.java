package com.onlinenewsmagazine;

import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.infrastructure.AccountsStandingAdapter;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.bouncycastle.Argon2PasswordHasher;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.nimbus.JwtTokenIssuer;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql.AccountRepositoryAdapter;
import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.port.BlockMarkSeal;
import com.onlinenewsmagazine.platform.domain.port.TokenVerifier;
import com.onlinenewsmagazine.platform.infrastructure.EdgeCookiesAdapter;
import com.onlinenewsmagazine.platform.infrastructure.OperationLogAdapter;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtBlockMarkSeal;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtTokenVerifier;
import com.onlinenewsmagazine.shared.IdGenerator;
import com.onlinenewsmagazine.shared.OperationLog;
import java.time.Clock;
import java.util.UUID;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * The one composition root (ARC-115, ARCHITECTURE.md §3): it alone chooses adapters, holds the live / local /
 * test switch and reads the feature flags (ISO-005, ISO-015).
 */
@Configuration
@EnableConfigurationProperties(EdgeSettings.class)
public class CompositionRoot {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public IdGenerator idGenerator() {
        return UUID::randomUUID;
    }

    @Bean
    public OperationLog operationLog() {
        return new OperationLogAdapter();
    }

    @Bean
    public AccountRepository accountRepository(JdbcClient database) {
        return new AccountRepositoryAdapter(database);
    }

    @Bean
    public PasswordHasher passwordHasher() {
        return new Argon2PasswordHasher();
    }

    @Bean
    public TokenIssuer tokenIssuer(EdgeSettings settings) {
        return new JwtTokenIssuer(settings.keyBytes());
    }

    @Bean
    public TokenVerifier tokenVerifier(EdgeSettings settings, Clock clock) {
        return new JwtTokenVerifier(settings.keyBytes(), clock);
    }

    @Bean
    public AccountStandingSource accountStandingSource(AccountRepository accounts) {
        return new AccountsStandingAdapter(accounts);
    }

    @Bean
    public BlockMarkSeal blockMarkSeal(EdgeSettings settings) {
        return new JwtBlockMarkSeal(settings.keyBytes());
    }

    @Bean
    public EdgeCookies edgeCookies(BlockMarkSeal marks, EdgeSettings settings) {
        return new EdgeCookiesAdapter(marks, settings.secureCookies());
    }
}
