package com.esignflow.document_service.document.service;


import com.esignflow.document_service.document.domain.Document;
import com.esignflow.document_service.document.domain.DocumentRepository;
import com.esignflow.document_service.document.domain.DocumentStatus;
import com.esignflow.document_service.document.event.DocumentCancelledEvent;
import com.esignflow.document_service.document.event.DocumentCancelledPayload;
import com.esignflow.document_service.document.event.DocumentSentEvent;
import com.esignflow.document_service.document.event.DocumentSentPayload;
import com.esignflow.document_service.document.exception.DocumentNotFoundException;
import com.esignflow.document_service.document.exception.InvalidDocumentStatusTransitionException;
import com.esignflow.document_service.document.exception.SendValidationException;
import com.esignflow.document_service.signer.domain.Signer;
import com.esignflow.document_service.signer.domain.SignerRepository;
import com.esignflow.document_service.storage.StorageService;
import com.esignflow.document_service.user.User;
import com.esignflow.document_service.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DocumentWorkflowService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DocumentRepository documents;
    private final ApplicationEventPublisher events;
    private final StorageService storageService;
    private final SignerRepository signerRepository;
    private final UserRepository userRepository;

    @Transactional
    public Document send(UUID docId, UUID ownerId){
        Document doc = findOwned(docId, ownerId);

        // state of doc check first
        if(doc.getStatus() != DocumentStatus.DRAFT){
            throw new InvalidDocumentStatusTransitionException(doc.getStatus(), DocumentStatus.PENDING_SIGNATURE);
        }

        // Business validation
        if(!storageService.exists(doc.getStorageKey())){
            throw new SendValidationException("Document file does not exist in storage");
        }
        List<Signer> signers = signerRepository.findByDocumentIdOrderBySigningOrderAsc(docId);
        if(signers.isEmpty()){
            throw new SendValidationException("Document must have at least one signer before sending");
        }
        signers.stream()
                .filter(s -> s.getEmail() == null || !EMAIL.matcher(s.getEmail()).matches())
                .findFirst()
                .ifPresent(s -> {
                    throw new SendValidationException("Signer has an invalid email address : " + s.getEmail());
                });

        // Transition state
        doc.send();
        documents.save(doc);

        // Publish event
        User owner = userRepository.findById(doc.getOwnerID()).orElseThrow();
        var payloads = signers.stream().map(s -> new DocumentSentPayload(doc.getId(), owner.getFullName(), owner.getId(), doc.getTitle(),s.getId(), s.getFullName(), s.getEmail(), s.getSigningOrder())).toList();
        events.publishEvent(new DocumentSentEvent(payloads));

        return doc;

    }

    @Transactional
    public Document cancel(UUID docId, UUID ownerId){
        Document doc = findOwned(docId, ownerId);
        doc.cancel();
        documents.save(doc);
        User owner = userRepository.findById(doc.getOwnerID()).orElseThrow();
        events.publishEvent(new DocumentCancelledEvent(new DocumentCancelledPayload(doc.getId(), owner.getFullName(), owner.getId(), doc.getTitle())));
        return doc;
    }

    private Document findOwned(UUID docId, UUID ownerId){
        return documents.findByIdAndOwnerID(docId, ownerId)
                .orElseThrow(() -> new DocumentNotFoundException(docId));
    }

}
