package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.command.SignUpCommand;
import com.onlinenewsmagazine.accounts.application.usecase.SignUpUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** NEWS-BR-13: anybody can open an account for themselves. */
@RestController
@RequestMapping("/v1/accounts")
class AccountsController {

    private final SignUpUseCase signUpUseCase;

    AccountsController(SignUpUseCase signUpUseCase) {
        this.signUpUseCase = signUpUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse signUp(@RequestBody SignUpRequest request) {
        return AccountResponse.of(signUpUseCase.execute(new SignUpCommand(request.email(), request.password())));
    }
}
