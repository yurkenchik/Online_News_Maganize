package com.onlinenewsmagazine.platform.presentation;

import com.onlinenewsmagazine.platform.application.command.AuthenticateRequestCommand;
import com.onlinenewsmagazine.platform.application.error.BlockedAtTheEdgeException;
import com.onlinenewsmagazine.platform.application.error.SignedOutElsewhereException;
import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.application.result.EdgeDecision;
import com.onlinenewsmagazine.platform.application.result.EdgeOutcome;
import com.onlinenewsmagazine.platform.application.usecase.AuthenticateRequestUseCase;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.WebUtils;

/** The one check at the edge: every API request learns who is asking before anything else runs (NEWS-DEC-62). */
final class AuthenticationFilter extends OncePerRequestFilter {

    static final String ACTOR = "magazine.actor";

    private final AuthenticateRequestUseCase authenticateRequestUseCase;
    private final EdgeCookies edgeCookies;
    private final HandlerExceptionResolver handlerExceptionResolver;

    AuthenticationFilter(
            AuthenticateRequestUseCase authenticateRequestUseCase,
            EdgeCookies edgeCookies,
            HandlerExceptionResolver handlerExceptionResolver) {
        this.authenticateRequestUseCase = authenticateRequestUseCase;
        this.edgeCookies = edgeCookies;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/v1/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        EdgeOutcome outcome;
        try {
            outcome = authenticateRequestUseCase.execute(new AuthenticateRequestCommand(
                    cookie(request, EdgeCookies.TOKEN), cookie(request, EdgeCookies.BLOCK_MARK)));
        } catch (RuntimeException failure) {
            refuse(request, response, failure);
            return;
        }
        if (outcome.blockEnded()) {
            response.addHeader(HttpHeaders.SET_COOKIE, edgeCookies.blockEnded());
        }
        switch (outcome.decision()) {
            case EdgeDecision.Visitor visitor -> chain.doFilter(request, response);
            case EdgeDecision.Person person -> {
                request.setAttribute(ACTOR, person.actor());
                chain.doFilter(request, response);
            }
            case EdgeDecision.Blocked blocked -> {
                response.addHeader(HttpHeaders.SET_COOKIE, edgeCookies.blocked(blocked.accountId()));
                refuse(request, response, new BlockedAtTheEdgeException(blocked.reason()));
            }
            case EdgeDecision.SignedOutElsewhere gone -> {
                response.addHeader(HttpHeaders.SET_COOKIE, edgeCookies.signedOut());
                refuse(request, response, new SignedOutElsewhereException());
            }
        }
    }

    /** The filter runs before the controllers, so it hands its refusals to the same ErrorMapper itself. */
    private void refuse(HttpServletRequest request, HttpServletResponse response, RuntimeException refusal) {
        if (handlerExceptionResolver.resolveException(request, response, null, refusal) == null) {
            throw refusal;
        }
    }

    private static Optional<String> cookie(HttpServletRequest request, String name) {
        return Optional.ofNullable(WebUtils.getCookie(request, name)).map(Cookie::getValue);
    }
}
