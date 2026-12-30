package com.onlinenewsmagazine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinenewsmagazine.accounts.domain.port.AccountEvents;
import com.onlinenewsmagazine.accounts.domain.port.PasswordHasher;
import com.onlinenewsmagazine.accounts.domain.port.TokenIssuer;
import com.onlinenewsmagazine.accounts.domain.repository.AccountRepository;
import com.onlinenewsmagazine.accounts.infrastructure.AccountEventsAdapter;
import com.onlinenewsmagazine.accounts.infrastructure.TokenIssuerAdapter;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.bouncycastle.Argon2PasswordHasher;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql.AccountRepositoryAdapter;
import com.onlinenewsmagazine.accounts.infrastructure.vendors.postgresql.AccountsStandingAdapter;
import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.application.published.EventPublisher;
import com.onlinenewsmagazine.platform.application.published.SignInTokenSigner;
import com.onlinenewsmagazine.platform.domain.port.AccountStandingSource;
import com.onlinenewsmagazine.platform.domain.port.BlockMarkSeal;
import com.onlinenewsmagazine.platform.domain.port.DomainEventReceiver;
import com.onlinenewsmagazine.platform.infrastructure.EdgeCookiesAdapter;
import com.onlinenewsmagazine.platform.infrastructure.InProcessEventPublisher;
import com.onlinenewsmagazine.platform.infrastructure.OperationLogAdapter;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtBlockMarkSeal;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtSignInTokenCodec;
import com.onlinenewsmagazine.shared.IdGenerator;
import com.onlinenewsmagazine.shared.OperationLog;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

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
    public AccountRepository accountRepository(JdbcClient jdbcClient) {
        return new AccountRepositoryAdapter(jdbcClient);
    }

    @Bean
    public EventPublisher eventPublisher(
            ObjectProvider<DomainEventReceiver> domainEventReceivers,
            PlatformTransactionManager transactionManager,
            OperationLog operationLog) {
        return new InProcessEventPublisher(
                () -> domainEventReceivers.orderedStream().toList(), transactionManager, operationLog);
    }

    @Bean
    public AccountEvents accountEvents(
            EventPublisher eventPublisher, IdGenerator idGenerator, ObjectMapper objectMapper) {
        return new AccountEventsAdapter(eventPublisher, idGenerator, objectMapper);
    }

    @Bean
    public PasswordHasher passwordHasher() {
        return new Argon2PasswordHasher();
    }

    @Bean
    public TokenIssuer tokenIssuer(SignInTokenSigner signInTokenSigner) {
        return new TokenIssuerAdapter(signInTokenSigner);
    }

    @Bean
    public JwtSignInTokenCodec signInTokenCodec(EdgeSettings edgeSettings, Clock clock) {
        return new JwtSignInTokenCodec(edgeSettings.keyBytes(), clock);
    }

    @Bean
    public AccountStandingSource accountStandingSource(JdbcClient jdbcClient) {
        return new AccountsStandingAdapter(jdbcClient);
    }

    @Bean
    public BlockMarkSeal blockMarkSeal(EdgeSettings edgeSettings) {
        return new JwtBlockMarkSeal(edgeSettings.keyBytes());
    }

    @Bean
    public EdgeCookies edgeCookies(BlockMarkSeal blockMarkSeal, EdgeSettings edgeSettings) {
        return new EdgeCookiesAdapter(blockMarkSeal, edgeSettings.secureCookies());
    }
}
