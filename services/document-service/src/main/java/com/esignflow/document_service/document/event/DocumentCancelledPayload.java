package com.esignflow.document_service.document.event;

import java.util.UUID;

public record DocumentCancelledPayload(
        UUID documentId,
        String ownerName,
        UUID ownerId,
        String documentTitle
) {
}
