package com.onlinenewsmagazine.platform.presentation;

import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.application.usecase.AuthenticateRequest;
import com.onlinenewsmagazine.shared.Actor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

/** The one check at the edge: every API request learns who is asking before anything else runs (NEWS-DEC-62). */
final class AuthenticationFilter extends OncePerRequestFilter {

    static final String ACTOR = "magazine.actor";

    private final AuthenticateRequest authenticate;

    AuthenticationFilter(AuthenticateRequest authenticate) {
        this.authenticate = authenticate;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/v1/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Optional<Actor> actor = Optional.ofNullable(WebUtils.getCookie(request, EdgeCookies.TOKEN))
                .map(Cookie::getValue)
                .flatMap(authenticate::execute);
        actor.ifPresent(person -> request.setAttribute(ACTOR, person));
        chain.doFilter(request, response);
    }
}
