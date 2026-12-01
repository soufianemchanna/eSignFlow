package com.esignflow.document_service.signer.domain;

import com.esignflow.document_service.common.constant.Civility;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "signers")
@Data @Builder
@NoArgsConstructor
@AllArgsConstructor
public class Signer {
    @Id
    private UUID id;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "civility", nullable = false)
    private Civility civility;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    @Column(name = "signing_order", nullable = false)
    private int signingOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SignerStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "signed_at")
    private Instant signedAt;

    public String getFullName() {
        return Stream.of(
                        civility.name(),
                        firstName,
                        lastName
                )
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining(" "));
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
