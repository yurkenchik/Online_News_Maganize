package com.onlinenewsmagazine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Online news magazine service entrypoint.
 *
 * <p>Bounded contexts live under this base package, each package-by-layer-within-context ({@code
 * domain / application / infrastructure / presentation}) per the pipeline's ARC rule-set. The
 * entrypoint conventionally sits in the root package.
 */
@SpringBootApplication
public class OnlineNewsMagazineApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineNewsMagazineApplication.class, args);
    }
}
