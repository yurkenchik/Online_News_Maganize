package com.onlinenewsmagazine;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Backbone smoke test — proves the Spring context boots. */
@SpringBootTest
@ActiveProfiles("test")
class OnlineNewsMagazineApplicationTests {

    @Test
    void contextLoads() {
        // Fails if any bean fails to wire.
    }
}
