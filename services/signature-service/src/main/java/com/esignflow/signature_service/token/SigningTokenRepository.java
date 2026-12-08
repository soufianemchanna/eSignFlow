package com.esignflow.signature_service.token;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SigningTokenRepository extends JpaRepository<SigningToken, UUID> {
    Optional<SigningToken> findByTokenHash(String tokenHash);
}
