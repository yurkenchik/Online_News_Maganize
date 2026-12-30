package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.usecase.ChangePassword;
import com.onlinenewsmagazine.accounts.application.usecase.DeleteOwnAccount;
import com.onlinenewsmagazine.accounts.application.usecase.GetOwnAccount;
import com.onlinenewsmagazine.accounts.application.usecase.KeepFirstPassword;
import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.shared.Actor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** What a signed-in person does with their own account. */
@RestController
@RequestMapping("/v1/accounts/me")
class OwnAccountController {

    private final GetOwnAccount getOwnAccount;
    private final ChangePassword changePassword;
    private final KeepFirstPassword keepFirstPassword;
    private final DeleteOwnAccount deleteOwnAccount;
    private final EdgeCookies cookies;

    OwnAccountController(
            GetOwnAccount getOwnAccount,
            ChangePassword changePassword,
            KeepFirstPassword keepFirstPassword,
            DeleteOwnAccount deleteOwnAccount,
            EdgeCookies cookies) {
        this.getOwnAccount = getOwnAccount;
        this.changePassword = changePassword;
        this.keepFirstPassword = keepFirstPassword;
        this.deleteOwnAccount = deleteOwnAccount;
        this.cookies = cookies;
    }

    @GetMapping
    AccountView me(Actor actor) {
        return getOwnAccount.execute(actor);
    }

    @PutMapping("/first-password-offer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void keepFirstPassword(@RequestBody FirstPasswordAnswer keep, Actor actor) {
        keepFirstPassword.execute(actor);
    }

    @DeleteMapping
    ResponseEntity<Void> delete(Actor actor) {
        deleteOwnAccount.execute(actor);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.signedOut())
                .build();
    }

    @PutMapping("/password")
    ResponseEntity<Void> changePassword(@RequestBody NewPasswordRequest request, Actor actor) {
        String token = changePassword.execute(request.newPassword(), actor);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.signedIn(token))
                .build();
    }
}
