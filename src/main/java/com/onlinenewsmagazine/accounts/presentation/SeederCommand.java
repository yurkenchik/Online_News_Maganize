package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.command.SeedSystemAdministratorCommand;
import com.onlinenewsmagazine.accounts.application.usecase.SeedSystemAdministratorUseCase;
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

    private final SeedSystemAdministratorUseCase seedSystemAdministratorUseCase;
    private final SeedSettings seedSettings;
    private int exitCode;

    SeederCommand(SeedSystemAdministratorUseCase seedSystemAdministratorUseCase, SeedSettings seedSettings) {
        this.seedSystemAdministratorUseCase = seedSystemAdministratorUseCase;
        this.seedSettings = seedSettings;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        try {
            seedSystemAdministratorUseCase.execute(
                    new SeedSystemAdministratorCommand(seedSettings.email(), seedSettings.password()));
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
