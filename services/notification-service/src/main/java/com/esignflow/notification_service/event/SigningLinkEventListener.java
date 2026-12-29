package com.esignflow.notification_service.event;

import com.esignflow.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class SigningLinkEventListener {
    private static final Logger log = LoggerFactory.getLogger(SigningLinkEventListener.class);
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public SigningLinkEventListener(ObjectMapper objectMapper, NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${esignflow.kafka.signature-topic}")
    public void onMessage(String message){
        SigningLinkEvent event;
        try {
            event = objectMapper.readValue(message, SigningLinkEvent.class);
        } catch (JacksonException e) {
            log.error("Unparseable signing link event, skipping: {}", e.getOriginalMessage());
            return;
        }

        if(SigningLinkEvent.SIGNING_LINK_CREATED.equals(event.eventType())){
            notificationService.handleSigningLinkCreated(event);
        } else{
            log.debug("Ignoring eventType={} eventId={}", event.eventType(), event.eventId());
        }

    }
}
