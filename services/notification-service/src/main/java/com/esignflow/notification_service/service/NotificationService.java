package com.esignflow.notification_service.service;


import com.esignflow.notification_service.domain.Notification;
import com.esignflow.notification_service.domain.NotificationRepository;
import com.esignflow.notification_service.domain.NotificationType;
import com.esignflow.notification_service.email.EmailService;
import com.esignflow.notification_service.email.SigningLinkBuilder;
import com.esignflow.notification_service.event.DocumentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final EmailService emailService;
    private final SigningLinkBuilder signingLinkBuilder;
    private final NotificationRepository notificationRepository;

    public NotificationService(EmailService emailService, SigningLinkBuilder signingLinkBuilder, NotificationRepository notificationRepository) {
        this.emailService = emailService;
        this.signingLinkBuilder = signingLinkBuilder;
        this.notificationRepository = notificationRepository;
    }

    public void handleSentForSignature(DocumentEvent event){
        DocumentEvent.Payload p = event.payload();
        if(p==null || p.signerEmail() == null || p.signerEmail().isBlank()){
            log.warn("Skipping event {}: no signer email", event.eventId());
            return;
        }
        String title = orDefault(p.documentTitle(), "Untitled Document");
        String subject  = "Please sign the document: " + title;

        Notification notification = notificationRepository.save(
                Notification.pending(
                       event.eventId(),
                        NotificationType.PLEASE_SIGN,
                        p.signerEmail(),
                        subject
                )
        );

        try{
            emailService.sendPleaseSign(
                    p.signerEmail(),
                    subject,
                    orDefault(p.signerName(), "there"),
                    orDefault(p.ownerName(), "Someone"),
                    title,
                    signingLinkBuilder.buildFor(p.signerId())
            );
            notification.markAsSent();
            log.info("event=PLEASE_SIGN_SENT eventId={} documentId={} signerId={}", event.eventId(), p.documentId(), p.signerId());
        } catch (Exception e){
            notification.markAsFailed(e.getMessage());
            log.error("event=PLEASE_SIGN_FAILED eventId={} documentId={} signerId={}", event.eventId(), p.documentId(), p.signerId(), e);
        }
        notificationRepository.save(notification);
    }

    // helper method
    private static String orDefault(String value, String fallback){
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
