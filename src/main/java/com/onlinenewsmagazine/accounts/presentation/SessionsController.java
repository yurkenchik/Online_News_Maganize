package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.result.SignedIn;
import com.onlinenewsmagazine.accounts.application.usecase.SignIn;
import com.onlinenewsmagazine.accounts.domain.error.BlockedException;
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

    private final SignIn signIn;
    private final EdgeCookies cookies;

    SessionsController(SignIn signIn, EdgeCookies cookies) {
        this.signIn = signIn;
        this.cookies = cookies;
    }

    @PostMapping
    ResponseEntity<AccountView> signIn(@RequestBody Credentials credentials, HttpServletResponse response) {
        SignedIn signedIn;
        try {
            signedIn = signIn.execute(credentials.email(), credentials.password());
        } catch (BlockedException blocked) {
            // This browser keeps showing the reason from now on, signed in or not (ACC-DEC-09).
            response.addHeader(HttpHeaders.SET_COOKIE, cookies.blocked(blocked.accountId()));
            throw blocked;
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookies.signedIn(signedIn.token()))
                .body(signedIn.account());
    }

    @DeleteMapping("/current")
    ResponseEntity<Void> signOut() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.signedOut())
                .build();
    }
}
