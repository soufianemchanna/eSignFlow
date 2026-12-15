package com.esignflow.signature_service.messaging;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class SigningLinkEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(SigningLinkEventPublisher.class);
    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public SigningLinkEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper, Clock clock) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void publishLinkCreated(SigningLinkCreatedPayload payload){
        EventEnvelope<SigningLinkCreatedPayload> envelope = new EventEnvelope<>(
                UUID.randomUUID(),
                EventTypes.SIGNING_LINK_CREATED,
                clock.instant(),
                payload.documentId().toString(),
                payload
        );
        String json;
        json = objectMapper.writeValueAsString(envelope);

        String key = payload.signerId().toString();
        try{
            kafkaTemplate.send(Topics.SIGNATURE_EVENTS, key, json)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new EventPublishingException("Interrupted while publishing " + EventTypes.SIGNING_LINK_CREATED, e);
        } catch (ExecutionException | TimeoutException e){
            throw new EventPublishingException("Could not publish " + EventTypes.SIGNING_LINK_CREATED, e);
        }

        log.info("Event published eventType={} eventId={} documentId={} signerId={}",
                EventTypes.SIGNING_LINK_CREATED, envelope.eventId(), payload.documentId(), payload.signerId());
    }

}
