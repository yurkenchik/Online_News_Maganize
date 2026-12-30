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
import com.onlinenewsmagazine.platform.infrastructure.InOneTransactionAdvisor;
import com.onlinenewsmagazine.platform.infrastructure.InProcessEventPublisher;
import com.onlinenewsmagazine.platform.infrastructure.OperationLogAdapter;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtBlockMarkSeal;
import com.onlinenewsmagazine.platform.infrastructure.vendors.nimbus.JwtSignInTokenCodec;
import com.onlinenewsmagazine.shared.IdGenerator;
import com.onlinenewsmagazine.shared.OperationLog;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Role;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * The composition root (ARC-115, ARCHITECTURE.md §3): it chooses the adapters and registers every use case, so the
 * application layer needs no framework annotation (ARC-010). The live / local / test switch comes with the first module
 * that needs AWS, and the startup check of event receivers with the first module that receives events.
 */
@Configuration
@EnableConfigurationProperties(EdgeSettings.class)
@ComponentScan(
        useDefaultFilters = false,
        includeFilters = @Filter(type = FilterType.REGEX, pattern = ".*\\.application\\.usecase\\.\\w+UseCase"))
public class CompositionRoot {

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE) // only then does the framework put it around the use cases
    public static InOneTransactionAdvisor inOneTransactionAdvisor(BeanFactory beanFactory) {
        return new InOneTransactionAdvisor(beanFactory);
    }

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
