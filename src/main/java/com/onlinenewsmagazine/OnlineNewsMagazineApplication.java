package com.onlinenewsmagazine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Online news magazine service entrypoint.
 *
 * <p>Bounded contexts live under this base package, each package-by-layer-within-context ({@code
 * domain / application / infrastructure / presentation}) per the pipeline's ARC rule-set. The
 * entrypoint conventionally sits in the root package.
 */
@SpringBootApplication(
        exclude = UserDetailsServiceAutoConfiguration.class) // people are in Accounts, not in the framework
public class OnlineNewsMagazineApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext application = SpringApplication.run(OnlineNewsMagazineApplication.class, args);
        if (application.getEnvironment().matchesProfiles("seed")) {
            System.exit(SpringApplication.exit(application));
        }
    }
}
