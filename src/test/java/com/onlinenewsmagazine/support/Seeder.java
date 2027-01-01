package com.onlinenewsmagazine.support;

import com.onlinenewsmagazine.OnlineNewsMagazineApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Runs the seeder as the operator does: a separate start of the same application, without a web server. */
public final class Seeder {

    private Seeder() {}

    /** Answers the exit code the operator's terminal sees. */
    public static int run(String email, String password) {
        return SpringApplication.exit(new SpringApplicationBuilder(OnlineNewsMagazineApplication.class)
                .web(WebApplicationType.NONE)
                .profiles("seed")
                .run("--magazine.seed.email=" + email, "--magazine.seed.password=" + password));
    }
}
