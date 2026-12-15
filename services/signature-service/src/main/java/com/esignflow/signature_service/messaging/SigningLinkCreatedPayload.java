package com.esignflow.signature_service.messaging;

import java.time.Instant;
import java.util.UUID;

public record SigningLinkCreatedPayload(
        UUID documentId,
        UUID signerId,
        String signerEmail,
        String signerName,
        String documentTitle,
        String signingUrl,
        String ownerName,
        Instant expireAt
) {
    @Override
    public String toString(){
        return "SigningLinkCreatedPayload[documentId=" + documentId + ", signerId=" + signerId + "]";
    }
}
