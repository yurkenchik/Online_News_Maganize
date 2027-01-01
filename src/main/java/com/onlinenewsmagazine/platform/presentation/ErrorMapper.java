package com.onlinenewsmagazine.platform.presentation;

import com.onlinenewsmagazine.shared.DomainException;
import com.onlinenewsmagazine.shared.ErrorKind;
import com.onlinenewsmagazine.shared.OperationLog;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The one place that turns failures into answers (ARCHITECTURE.md §4, error contract): the magazine's own refusals,
 * the framework's, an unreachable database, and whatever nobody expected.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ErrorMapper extends ResponseEntityExceptionHandler {

    private final OperationLog operationLog;

    ErrorMapper(OperationLog operationLog) {
        this.operationLog = operationLog;
    }

    @ExceptionHandler
    ResponseEntity<ErrorResponse> refused(DomainException refusal) {
        return answer(
                statusOf(refusal.kind()),
                new ErrorResponse(refusal.code(), refusal.getMessage(), refusal.details(), refusal.isRetryable()));
    }

    @ExceptionHandler({
        DataAccessResourceFailureException.class,
        CannotCreateTransactionException.class,
        TransactionSystemException.class
    })
    ResponseEntity<ErrorResponse> databaseUnreachable(RuntimeException failure) {
        report("The database can't be reached", failure);
        return answer(
                HttpStatus.SERVICE_UNAVAILABLE,
                new ErrorResponse(
                        "platform.unavailable",
                        "The magazine is not available right now. Please try again later.",
                        List.of(),
                        true));
    }

    @ExceptionHandler
    ResponseEntity<ErrorResponse> unexpected(Exception failure) {
        report("A request failed unexpectedly", failure);
        return answer(
                HttpStatus.INTERNAL_SERVER_ERROR,
                new ErrorResponse("platform.failed", "Something went wrong. Please try again.", List.of(), false));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException broken, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return super.handleExceptionInternal(
                broken,
                new ErrorResponse("platform.not-readable", "The request could not be read.", List.of(), false),
                json(headers),
                status,
                request);
    }

    /** Every refusal the framework raises itself passes here. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception refusal, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return super.handleExceptionInternal(refusal, frameworkRefusal(status), json(headers), status, request);
    }

    private static ErrorResponse frameworkRefusal(HttpStatusCode status) {
        String name = HttpStatus.valueOf(status.value()).name();
        String message = status.value() == HttpStatus.NOT_FOUND.value()
                ? "There is nothing at this address."
                : "The magazine can't handle this request.";
        return new ErrorResponse(
                "platform." + name.toLowerCase(Locale.ROOT).replace('_', '-'), message, List.of(), false);
    }

    private static ResponseEntity<ErrorResponse> answer(HttpStatus status, ErrorResponse body) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    private static HttpHeaders json(HttpHeaders headers) {
        HttpHeaders answered = new HttpHeaders();
        answered.putAll(headers);
        answered.setContentType(MediaType.APPLICATION_JSON);
        return answered;
    }

    /** The failure's own message stays out of the log: it may repeat a person's email. */
    private void report(String title, Exception failure) {
        Throwable cause = failure;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        operationLog.error(
                title,
                Map.of(
                        "failure", failure.getClass().getName(),
                        "cause", cause.getClass().getName(),
                        "at", List.of(cause.getStackTrace()).stream().limit(15).toList()));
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
