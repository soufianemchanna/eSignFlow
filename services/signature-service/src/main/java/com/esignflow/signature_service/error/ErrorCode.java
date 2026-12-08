package com.esignflow.signature_service.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public enum ErrorCode {

    INVALID_SIGNING_TOKEN(HttpStatus.NOT_FOUND),
    SIGNING_TOKEN_EXPIRED(HttpStatus.GONE),
    ALREADY_SIGNED(HttpStatus.CONFLICT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }
}
