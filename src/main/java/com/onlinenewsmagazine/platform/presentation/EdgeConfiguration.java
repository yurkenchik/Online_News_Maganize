package com.onlinenewsmagazine.platform.presentation;

import com.onlinenewsmagazine.platform.application.published.EdgeCookies;
import com.onlinenewsmagazine.platform.application.usecase.AuthenticateRequestUseCase;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Puts the edge check in front of every request. The framework's own sign-in, sessions and form tokens are off:
 * the token cookie is SameSite=Strict, so another site can't act for a signed-in person (ACC-DEC-28).
 */
@Configuration
@ConditionalOnWebApplication
class EdgeConfiguration implements WebMvcConfigurer {

    @Bean
    SecurityFilterChain edge(
            HttpSecurity http,
            AuthenticateRequestUseCase authenticateRequestUseCase,
            EdgeCookies edgeCookies,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver)
            throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .addFilterBefore(
                        new AuthenticationFilter(authenticateRequestUseCase, edgeCookies, handlerExceptionResolver),
                        AuthorizationFilter.class)
                .build();
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new ActorArgumentResolver());
    }
}
