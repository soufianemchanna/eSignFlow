package com.esignflow.signature_service.messaging;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentSentForSignaturePayload(
        UUID documentId,
        UUID signerId,
        String signerEmail,
        String signerName,
        String documentTitle,
        String ownerName
) {
    public List<String> missingRequiredFields(){
        List<String> missing = new ArrayList<>();
        if(documentId == null) missing.add("documentId");
        if(signerId == null) missing.add("signerId");
        if(isBlank(signerEmail)) missing.add("signerEmail");
        if(isBlank(signerName)) missing.add("signerName");
        if(isBlank(documentTitle)) missing.add("documentTitle");
        return missing;
    }

    private static boolean isBlank(String val){
        return  val == null || val.isBlank();
    }
}
