package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.usecase.GetOwnAccount;
import com.onlinenewsmagazine.accounts.application.usecase.SignUp;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Opening an account and looking at one's own. */
@RestController
@RequestMapping("/v1/accounts")
class AccountsController {

    private final SignUp signUp;
    private final GetOwnAccount getOwnAccount;

    AccountsController(SignUp signUp, GetOwnAccount getOwnAccount) {
        this.signUp = signUp;
        this.getOwnAccount = getOwnAccount;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AccountView signUp(@RequestBody Credentials credentials) {
        return signUp.execute(credentials.email(), credentials.password());
    }

    @GetMapping("/me")
    AccountView me(Actor actor) {
        return getOwnAccount.execute(actor);
    }
}
