package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.usecase.SeedSystemAdministrator;
import com.onlinenewsmagazine.accounts.domain.error.SystemAdministratorExistsException;
import com.onlinenewsmagazine.shared.DomainException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** The operator's command: exists only when the application is started with the "seed" profile (ACC-DEC-13). */
@Component
@Profile("seed")
@EnableConfigurationProperties(SeedSettings.class)
class SeederCommand implements ApplicationRunner, ExitCodeGenerator {

    private final SeedSystemAdministrator seed;
    private final SeedSettings settings;
    private int exitCode;

    SeederCommand(SeedSystemAdministrator seed, SeedSettings settings) {
        this.seed = seed;
        this.settings = settings;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        try {
            seed.execute(settings.email(), settings.password());
            System.out.println("The System Administrator was created.");
        } catch (SystemAdministratorExistsException alreadyThere) {
            System.out.println(alreadyThere.getMessage());
        } catch (DomainException refusal) {
            System.err.println("The System Administrator was not created. " + refusal.getMessage());
            exitCode = 1;
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
