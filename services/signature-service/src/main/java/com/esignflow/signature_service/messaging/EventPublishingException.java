package com.esignflow.signature_service.messaging;

public class EventPublishingException extends RuntimeException{
    public EventPublishingException(String message, Throwable cause){
        super(message, cause);
    }
}
