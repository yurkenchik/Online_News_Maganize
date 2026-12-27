package com.onlinenewsmagazine;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The edge's settings, from the environment only; the server refuses to start without a long enough key. */
@Validated
@ConfigurationProperties("magazine.edge")
public record EdgeSettings(@NotNull @Size(min = 32) String signingKey, boolean secureCookies) {

    byte[] keyBytes() {
        return signingKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return "EdgeSettings[hidden]";
    }
}
