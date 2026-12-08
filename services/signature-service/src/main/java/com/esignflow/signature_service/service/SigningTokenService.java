package com.esignflow.signature_service.service;


import com.esignflow.signature_service.config.SigningProperties;
import com.esignflow.signature_service.error.ErrorCode;
import com.esignflow.signature_service.error.SigningTokenException;
import com.esignflow.signature_service.token.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;


@Service
public class SigningTokenService {
    private static final Logger log = LoggerFactory.getLogger(SigningTokenService.class);
    private final SigningTokenRepository signingTokenRepository;
    private final Clock clock;
    private final TokenGenerator tokenGenerator;
    private final SigningProperties props;

    public SigningTokenService(SigningTokenRepository signingTokenRepository, Clock clock, TokenGenerator tokenGenerator, SigningProperties props) {
        this.signingTokenRepository = signingTokenRepository;
        this.clock = clock;
        this.tokenGenerator = tokenGenerator;
        this.props = props;
    }

    @Transactional
    public IssuedToken issue(IssueTokenCommand command){
        Instant now = clock.instant();
        Instant expireAt = now.plus(props.tokenTtl());

        String rawToken = tokenGenerator.generate();
        SigningToken token = SigningToken.issue(command, tokenGenerator.hash(rawToken), expireAt, now);
        signingTokenRepository.save(token);

        log.info("Issued signing token with {} for documentId={} and signerId={}",token.getId(), command.documentId(), command.signerId());

        return new IssuedToken(token.getId(), rawToken, buildSigningUrl(rawToken), expireAt);
    }

    @Transactional(readOnly = true)
    public SigningToken resolve(String rawToken){
        SigningToken token = signingTokenRepository.findByTokenHash(tokenGenerator.hash(rawToken))
                .orElseThrow(() -> new SigningTokenException(
                        ErrorCode.INVALID_SIGNING_TOKEN, "Signing link is invalid"
                ));
        if(token.isRevoked()){
            throw new SigningTokenException(
                    ErrorCode.INVALID_SIGNING_TOKEN, "Signing link is invalid"
            );
        }
        if(token.isUsed()){
            throw new SigningTokenException(ErrorCode.ALREADY_SIGNED, "Document has already been signed");
        }
        if(token.isExpired(clock.instant())){
            throw new SigningTokenException(ErrorCode.SIGNING_TOKEN_EXPIRED, "Signing link has expired");
        }
        return token;
    }

    private String buildSigningUrl(String rawToken) {
        String base = props.baseUrl();
        String normalized = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        return normalized + "/" + rawToken;
    }
}
