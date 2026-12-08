package com.esignflow.signature_service;

import com.esignflow.signature_service.error.SigningTokenException;
import com.esignflow.signature_service.service.SigningTokenService;
import com.esignflow.signature_service.token.IssueTokenCommand;
import com.esignflow.signature_service.token.IssuedToken;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
@RequiredArgsConstructor
public class TokenSmokeRunner implements CommandLineRunner {

    private final SigningTokenService service;

    @Override
    public void run(String...  args){
        System.out.println("Token Smoke Runner ...");
        IssuedToken issued = service.issue(new IssueTokenCommand(
                UUID.randomUUID(), UUID.randomUUID(), "Sosmoch", "sosmoch@gmail.com", "Test Document"
        ));

        System.out.println("RAW TOKEN: " + issued.rawToken());
        System.out.println("SIGNING URL: " + issued.signingUrl());
        System.out.println("RESOLVED : " + service.resolve(issued.rawToken()).getSignerEmail());

        try {
            service.resolve("not-a-real-token");
        } catch (SigningTokenException e){
            System.out.println("INVALID   : " + e.getMessage());
        }
    }
}
