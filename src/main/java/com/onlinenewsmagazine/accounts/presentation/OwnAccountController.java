package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.command.ChangePasswordCommand;
import com.onlinenewsmagazine.accounts.application.usecase.ChangePasswordUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.DeleteOwnAccountUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.GetOwnAccountUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.KeepFirstPasswordUseCase;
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

    private final GetOwnAccountUseCase getOwnAccountUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final KeepFirstPasswordUseCase keepFirstPasswordUseCase;
    private final DeleteOwnAccountUseCase deleteOwnAccountUseCase;
    private final EdgeCookies edgeCookies;

    OwnAccountController(
            GetOwnAccountUseCase getOwnAccountUseCase,
            ChangePasswordUseCase changePasswordUseCase,
            KeepFirstPasswordUseCase keepFirstPasswordUseCase,
            DeleteOwnAccountUseCase deleteOwnAccountUseCase,
            EdgeCookies edgeCookies) {
        this.getOwnAccountUseCase = getOwnAccountUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.keepFirstPasswordUseCase = keepFirstPasswordUseCase;
        this.deleteOwnAccountUseCase = deleteOwnAccountUseCase;
        this.edgeCookies = edgeCookies;
    }

    @GetMapping
    AccountResponse me(Actor actor) {
        return AccountResponse.of(getOwnAccountUseCase.execute(actor));
    }

    @PutMapping("/first-password-offer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void keepFirstPassword(@RequestBody FirstPasswordOfferRequest request, Actor actor) {
        keepFirstPasswordUseCase.execute(actor);
    }

    @DeleteMapping
    ResponseEntity<Void> delete(Actor actor) {
        deleteOwnAccountUseCase.execute(actor);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, edgeCookies.signedOut())
                .build();
    }

    @PutMapping("/password")
    ResponseEntity<Void> changePassword(@RequestBody NewPasswordRequest request, Actor actor) {
        String token = changePasswordUseCase.execute(new ChangePasswordCommand(request.newPassword(), actor));
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, edgeCookies.signedIn(token))
                .build();
    }
}
