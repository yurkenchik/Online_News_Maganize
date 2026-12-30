package com.onlinenewsmagazine.platform.presentation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinenewsmagazine.platform.application.command.AuthenticateRequestCommand;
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
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

/** The one check at the edge: every API request learns who is asking before anything else runs (NEWS-DEC-62). */
final class AuthenticationFilter extends OncePerRequestFilter {

    static final String ACTOR = "magazine.actor";

    private final AuthenticateRequestUseCase authenticateRequestUseCase;
    private final EdgeCookies edgeCookies;
    private final ObjectMapper objectMapper;

    AuthenticationFilter(
            AuthenticateRequestUseCase authenticateRequestUseCase, EdgeCookies edgeCookies, ObjectMapper objectMapper) {
        this.authenticateRequestUseCase = authenticateRequestUseCase;
        this.edgeCookies = edgeCookies;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/v1/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        EdgeOutcome outcome = authenticateRequestUseCase.execute(new AuthenticateRequestCommand(
                cookie(request, EdgeCookies.TOKEN), cookie(request, EdgeCookies.BLOCK_MARK)));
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
                refuse(response, HttpStatus.FORBIDDEN, new ErrorResponse("blocked", blocked.reason(), List.of()));
            }
            case EdgeDecision.SignedOutElsewhere gone -> {
                response.addHeader(HttpHeaders.SET_COOKIE, edgeCookies.signedOut());
                refuse(
                        response,
                        HttpStatus.UNAUTHORIZED,
                        new ErrorResponse(
                                "platform.signed-out", "You were signed out. Please sign in again.", List.of()));
            }
        }
    }

    private void refuse(HttpServletResponse response, HttpStatus status, ErrorResponse answer) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), answer);
    }

    private static Optional<String> cookie(HttpServletRequest request, String name) {
        return Optional.ofNullable(WebUtils.getCookie(request, name)).map(Cookie::getValue);
    }
}
