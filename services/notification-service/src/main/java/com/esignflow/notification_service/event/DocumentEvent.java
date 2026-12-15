package com.esignflow.notification_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentEvent(
    UUID eventId,
    String eventType,
    Instant occurredAt,
    UUID aggregateId,
    Payload payload
) {
    public static final String SENT_FOR_SIGNATURE = "DOCUMENT_SENT_FOR_SIGNATURE";
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Payload(
      UUID documentId,
      UUID signerId,
      String signerEmail,
      String signerName,
      String documentTitle,
      String ownerName
    ){}
}
