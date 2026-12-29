package com.esignflow.signature_service.error;

public class SigningTokenException extends RuntimeException {
    private final ErrorCode errorCode;

    public SigningTokenException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getCode(){
        return this.errorCode;
    }
}
