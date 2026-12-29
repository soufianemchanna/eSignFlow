package com.esignflow.notification_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SigningLinkEvent(
    UUID eventId,
    String eventType,
    Instant occurredAt,
    UUID aggregateId,
    Payload payload
) {
    public static final String SIGNING_LINK_CREATED  = "SIGNING_LINK_CREATED";
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Payload(
      UUID documentId,
      UUID signerId,
      String signerEmail,
      String signerName,
      String documentTitle,
      String ownerName,
      String signingUrl,
      Instant expiresAt
    ){
        @Override
        public String toString() {
            return "Payload[documentId=" + documentId + ", signerId=" + signerId + "]";
        }
    }
}
