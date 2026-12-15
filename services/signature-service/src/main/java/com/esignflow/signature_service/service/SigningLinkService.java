package com.esignflow.signature_service.service;


import com.esignflow.signature_service.messaging.DocumentSentForSignaturePayload;
import com.esignflow.signature_service.messaging.SigningLinkCreatedPayload;
import com.esignflow.signature_service.messaging.SigningLinkEventPublisher;
import com.esignflow.signature_service.token.IssueTokenCommand;
import com.esignflow.signature_service.token.IssuedToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SigningLinkService {
    private final SigningTokenService tokenService;
    private final SigningLinkEventPublisher publisher;

    public void createAndAnnounce(DocumentSentForSignaturePayload sent){
        IssuedToken issued = tokenService.issue(new IssueTokenCommand(
                sent.documentId(),
                sent.signerId(),
                sent.signerName(),
                sent.signerEmail(),
                sent.documentTitle()
        ));

        publisher.publishLinkCreated(new SigningLinkCreatedPayload(
                sent.documentId(),
                sent.signerId(),
                sent.signerEmail(),
                sent.signerName(),
                sent.documentTitle(),
                issued.signingUrl(),
                sent.ownerName(),
                issued.expireAt()
        ));
    }
}
