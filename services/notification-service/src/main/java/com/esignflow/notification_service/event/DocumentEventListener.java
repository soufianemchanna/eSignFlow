package com.esignflow.notification_service.event;

import com.esignflow.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class DocumentEventListener {
    private static final Logger log = LoggerFactory.getLogger(DocumentEventListener.class);
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public DocumentEventListener(ObjectMapper objectMapper, NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${esignflow.kafka.topic}")
    public void onMessage(String message){
        DocumentEvent event;
        try {
            event = objectMapper.readValue(message, DocumentEvent.class);
        } catch (JacksonException e) {
            log.error("Unparseable event, skipping: {}", message, e);
            return;
        }

        if(DocumentEvent.SENT_FOR_SIGNATURE.equals(event.eventType())){
            notificationService.handleSentForSignature(event);
        } else{
            log.debug("Ignoring eventType={} eventId={}", event.eventType(), event.eventId());
        }

    }
}
