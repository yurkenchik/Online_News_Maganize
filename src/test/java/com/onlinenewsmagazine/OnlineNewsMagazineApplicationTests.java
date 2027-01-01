package com.onlinenewsmagazine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/** Backbone smoke test — proves the Spring context boots. */
@SpringBootTest
@ActiveProfiles("test")
class OnlineNewsMagazineApplicationTests {

    @Test
    void contextLoads(@Autowired ApplicationContext applicationContext) {
        assertThat(applicationContext.getBeansOfType(CompositionRoot.class)).hasSize(1);
    }
}
