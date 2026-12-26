package com.quantatechnologies.identity_service.messaging;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.quantatechnologies.identity_service.events.VerificationCodeCreated;

@Component
public class VerificationCodePublisher {

  private static final Logger log = LoggerFactory.getLogger(VerificationCodePublisher.class);

  private final RabbitTemplate rabbitTemplate;

  public VerificationCodePublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  // Spring calls this only after the transaction has committed.
  // If the transaction rolls back, this method is never called.
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void publish(VerificationCodeCreated created) {
    UUID eventId = UUID.randomUUID();

    VerificationCodeIssuedEvent event = new VerificationCodeIssuedEvent(
        eventId,
        "VerificationCodeIssued",
        1,
        Instant.now(),
        new VerificationCodeIssuedEvent.Payload(
            created.email(),
            created.fullName(),
            created.purpose().name(),
            created.code(),
            created.expiresAt()));

    try {
      rabbitTemplate.convertAndSend(
          RabbitConfig.EXCHANGE,
          RabbitConfig.VERIFICATION_CODE_ISSUED_KEY,
          event,
          message -> {
            message.getMessageProperties().setMessageId(eventId.toString());
            return message;
          });
      log.info("Published VerificationCodeIssued, eventId={}", eventId);
    } catch (AmqpException e) {
      // The code is already saved, but no email will be sent. Phase 4 fixes this gap.
      log.error("Could not publish VerificationCodeIssued, eventId={}, userId={}",
          eventId, created.userId(), e);
    }
  }
}
