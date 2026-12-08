package com.esignflow.signature_service.token;

import java.time.Instant;
import java.util.UUID;

public record IssuedToken(
        UUID tokenId,
        String rawToken,
        String signingUrl,
        Instant expireAt
) {
    @Override
    public String toString(){
        return "IssuedToken[tokenId=" + tokenId + ", expireAt=" + expireAt + "]";
    }
}
