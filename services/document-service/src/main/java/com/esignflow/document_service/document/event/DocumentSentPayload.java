package com.esignflow.document_service.document.event;

import java.util.UUID;

public record DocumentSentPayload(
        UUID documentId,
        String ownerName,
        UUID ownerId,
        String documentTitle,
        UUID signerId,
        String signerName,
        String signerEmail,
        int signerOrder
) {
}
