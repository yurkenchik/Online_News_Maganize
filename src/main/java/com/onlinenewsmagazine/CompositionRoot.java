package com.onlinenewsmagazine;

import com.onlinenewsmagazine.shared.IdGenerator;
import java.time.Clock;
import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The one composition root (ARC-115, ARCHITECTURE.md §3): it alone chooses adapters, holds the live / local /
 * test switch and reads the feature flags (ISO-005, ISO-015). The skeleton wires only time and identity.
 */
@Configuration
public class CompositionRoot {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public IdGenerator idGenerator() {
        return UUID::randomUUID;
    }
}
