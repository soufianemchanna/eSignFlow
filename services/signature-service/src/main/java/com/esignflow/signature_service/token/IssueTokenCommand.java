package com.esignflow.signature_service.token;

import java.util.UUID;

public record IssueTokenCommand(
        UUID documentId,
        UUID signerId,
        String signerName,
        String signerEmail,
        String documentTitle
) {
}
