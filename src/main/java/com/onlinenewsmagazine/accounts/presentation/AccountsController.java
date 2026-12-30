package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.usecase.SignUp;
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

    private final SignUp signUp;

    AccountsController(SignUp signUp) {
        this.signUp = signUp;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AccountView signUp(@RequestBody Credentials credentials) {
        return signUp.execute(credentials.email(), credentials.password());
    }
}
