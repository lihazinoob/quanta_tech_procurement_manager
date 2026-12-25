package com.quantatechnologies.notification_service.services;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.quantatechnologies.notification_service.config.RabbitConfig;
import com.quantatechnologies.notification_service.events.VerificationCodeIssuedEvent;

@Service
public class VerificationCodeListenerService {
  private static final Logger log = LoggerFactory.getLogger(VerificationCodeListenerService.class);

  private final VerificationEmailSendingService emailSendingService;

  public VerificationCodeListenerService(VerificationEmailSendingService emailSendingService) {
    this.emailSendingService = emailSendingService;
  }

  // Returning normally acks the message. Throwing rejects it.
  @RabbitListener(queues = RabbitConfig.QUEUE)
  public void onVerificationCodeIssued(VerificationCodeIssuedEvent event) {
    // A code that has already expired is useless, so skip the email
    if (event.payload().expiresAt().isBefore(Instant.now())) {
      log.warn("Skipping expired code, eventId={}", event.eventId());
      return;
    }

    emailSendingService.send(event.payload());
    log.info("Verification email sent, eventId={}", event.eventId());
  }
}
