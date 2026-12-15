package com.esignflow.signature_service.token;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "signing_tokens")
@Getter
public class SigningToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "signer_id", nullable = false, updatable = false)
    private UUID signerId;

    @Column(name = "document_id", nullable = false, updatable = false)
    private UUID documentId;

    @Column(name = "signer_name", nullable = false, updatable = false)
    private String signerName;

    @Column(name = "signer_email", nullable = false, updatable = false)
    private String signerEmail;

    @Column(name = "document_title", nullable = false, updatable = false)
    private String documentTitle;

    @Getter(AccessLevel.NONE)
    @Column(name = "token_hash", nullable = false, updatable = false, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SigningToken() {
        // for JPA
    }

    public static SigningToken issue(IssueTokenCommand command, String tokenHash, Instant expiresAt, Instant now){
        SigningToken token = new SigningToken();
        token.signerId = command.signerId();
        token.documentId = command.documentId();
        token.signerName = command.signerName();
        token.signerEmail = command.signerEmail();
        token.documentTitle = command.documentTitle();
        token.tokenHash = tokenHash;
        token.expiresAt = expiresAt;
        token.createdAt = now;
        return token;
    }

    public boolean isExpired(Instant now){
        return !now.isBefore(expiresAt);
    }

    public boolean isUsed(){
        return usedAt != null;
    }

    public boolean isRevoked(){
        return revokedAt != null;
    }
}
