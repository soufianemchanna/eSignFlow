package com.esignflow.signature_service.api;


import com.esignflow.signature_service.token.SigningToken;

import java.time.Instant;
import java.util.UUID;

public record SigningSessionResponse(
        DocumentInfo document,
        SignerInfo signer,
        Instant expiresAt
) {
    public record DocumentInfo(UUID id, String title){

    }

    public record SignerInfo(String name, String email){

    }

    public static SigningSessionResponse from(SigningToken token){
        return new SigningSessionResponse(
                new DocumentInfo(token.getDocumentId(), token.getDocumentTitle()),
                new SignerInfo(token.getSignerName(), token.getSignerEmail()),
                token.getExpiresAt()
        );
    }
}
