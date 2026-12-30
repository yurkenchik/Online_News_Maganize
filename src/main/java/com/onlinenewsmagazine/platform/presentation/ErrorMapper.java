package com.onlinenewsmagazine.platform.presentation;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** The one place that turns domain errors into answers (ARCHITECTURE.md §4, error contract). */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE) // before the framework, which would answer unreadable requests in its own shape
class ErrorMapper {

    @ExceptionHandler
    ResponseEntity<ErrorResponse> refused(DomainException refusal) {
        return ResponseEntity.status(statusOf(refusal.kind()))
                .body(new ErrorResponse(refusal.code(), refusal.getMessage(), refusal.details()));
    }

    @ExceptionHandler
    ResponseEntity<ErrorResponse> notReadable(HttpMessageNotReadableException broken) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("platform.not-readable", "The request could not be read.", List.of()));
    }

    private static HttpStatus statusOf(ErrorKind kind) {
        return switch (kind) {
            case NOT_VALID -> HttpStatus.UNPROCESSABLE_ENTITY;
            case NOT_SIGNED_IN -> HttpStatus.UNAUTHORIZED;
            case NOT_ALLOWED -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
    }
}
