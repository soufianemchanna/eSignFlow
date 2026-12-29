package com.esignflow.signature_service.api;


import com.esignflow.signature_service.service.SigningTokenService;
import com.esignflow.signature_service.token.SigningToken;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/signing")
public class SigningController {
    private final SigningTokenService tokenService;

    public SigningController(SigningTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("/{token}")
    public ResponseEntity<SigningSessionResponse> getSession(@PathVariable String token){
        SigningToken signingToken = tokenService.resolve(token);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(SigningSessionResponse.from(signingToken));
    }
}
