package com.esignflow.signature_service.messaging;


import com.esignflow.signature_service.service.SigningLinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class DocumentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(DocumentEventConsumer.class);
    private static final TypeReference<EventEnvelope<JsonNode>> ENVELOPE_TYPE = new TypeReference<>(){};

    private final SigningLinkService signingLinkService;
    private final ObjectMapper objectMapper;

    public DocumentEventConsumer(SigningLinkService signingLinkService, ObjectMapper objectMapper) {
        this.signingLinkService = signingLinkService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = Topics.DOCUMENTS_EVENTS)
    public void onMessage(String message){
        EventEnvelope<JsonNode> event;

        event = objectMapper.readValue(message, ENVELOPE_TYPE);
        if(!EventTypes.DOCUMENT_SENT_FOR_SIGNATURE.equals(event.eventType())){
            log.debug("Ignoring event with eventType={} eventId={}", event.eventType(), event.eventId());
            return;
        }

        if (event.payload() == null){
            log.error("Skipping eventId={} eventType={}: payload is missing", event.eventId(), event.eventType());
            return;
        }

        DocumentSentForSignaturePayload payload = objectMapper.treeToValue(event.payload(), DocumentSentForSignaturePayload.class);

        List<String> missing = payload.missingRequiredFields();
        if(!missing.isEmpty()){
            log.error("Skipping eventId={} eventType={}: payload is missing required fields: {}", event.eventId(), event.eventType(), missing);
            return;
        }
        log.info("Event received eventType={} eventId={} documentId={} signerId={}",
                event.eventType(), event.eventId(), payload.documentId(), payload.signerId());

        signingLinkService.createAndAnnounce(payload);
    }
}
