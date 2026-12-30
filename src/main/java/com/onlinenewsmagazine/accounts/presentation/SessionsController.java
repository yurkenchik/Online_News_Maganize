package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.command.SignInCommand;
import com.onlinenewsmagazine.accounts.application.error.BlockedException;
import com.onlinenewsmagazine.accounts.application.result.SignedIn;
import com.onlinenewsmagazine.accounts.application.usecase.SignInUseCase;
import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Signing in and out: the token goes into a cookie, never into the answer's body (ACC-DEC-28). */
@RestController
@RequestMapping("/v1/accounts/sessions")
class SessionsController {

    private final SignInUseCase signInUseCase;
    private final EdgeCookies edgeCookies;

    SessionsController(SignInUseCase signInUseCase, EdgeCookies edgeCookies) {
        this.signInUseCase = signInUseCase;
        this.edgeCookies = edgeCookies;
    }

    @PostMapping
    ResponseEntity<AccountResponse> signIn(@RequestBody SignInRequest request, HttpServletResponse response) {
        SignedIn signedIn;
        try {
            signedIn = signInUseCase.execute(new SignInCommand(request.email(), request.password()));
        } catch (BlockedException blocked) {
            // This browser keeps showing the reason from now on, signed in or not (ACC-DEC-09).
            response.addHeader(HttpHeaders.SET_COOKIE, edgeCookies.blocked(blocked.accountId()));
            throw blocked;
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, edgeCookies.signedIn(signedIn.token()))
                .body(AccountResponse.of(signedIn.account()));
    }

    @DeleteMapping("/current")
    ResponseEntity<Void> signOut() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, edgeCookies.signedOut())
                .build();
    }
}
