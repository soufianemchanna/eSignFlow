package com.esignflow.signature_service.error;


import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.util.regex.Pattern;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final Pattern TOKEN_SEGMENT = Pattern.compile("^(/api/v1/signing/)[^/]+");

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock){
        this.clock = clock;
    }

    @ExceptionHandler(SigningTokenException.class)
    public ResponseEntity<ApiError> handleSigningToken(SigningTokenException ex, HttpServletRequest request){
        ErrorCode code = ex.getCode();
        log.warn("Signing token rejected code={}", code);
        return build(code.getStatus(), code.name(), ex.getMessage(), request);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message, HttpServletRequest request){
        ApiError body = new ApiError(
                clock.instant(),
                status.value(),
                code,
                message,
                maskToken(request.getRequestURI())
        );
        return ResponseEntity.status(status).body(body);
    }

    private static String maskToken(String uri){
        return TOKEN_SEGMENT.matcher(uri).replaceFirst("$1{token}");
    }
}
