package com.quantatechnologies.identity_service.messaging;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.quantatechnologies.identity_service.entities.OutboxEvent;
import com.quantatechnologies.identity_service.enums.VerificationPurpose;
import com.quantatechnologies.identity_service.repositories.OutboxEventRepository;

import tools.jackson.databind.json.JsonMapper;

// Writes the "send this message" row into the outbox table.
// It must be called inside the caller's transaction, so the row is saved
// (or rolled back) together with the data it describes.
@Component
public class OutboxWriter {

  private static final String EVENT_TYPE = "VerificationCodeIssued";

  private final OutboxEventRepository outboxRepository;
  private final JsonMapper jsonMapper;

  public OutboxWriter(OutboxEventRepository outbox, JsonMapper jsonMapper) {
    this.outboxRepository = outbox;
    this.jsonMapper = jsonMapper;
  }

  public void enqueueVerificationCodeIssued(
      String email, 
      String fullName, 
      VerificationPurpose purpose, 
      String code, 
      Instant expiresAt
    ) {

    // Saving the row gives it its id, which is also the eventId of the message
    OutboxEvent row = outboxRepository.save(
        new OutboxEvent(
          EVENT_TYPE, 
          RabbitConfig.VERIFICATION_CODE_ISSUED_KEY, 
          expiresAt
        )
      );

      
    UUID eventId = row.getId();

    VerificationCodeIssuedEvent event = new VerificationCodeIssuedEvent(
        eventId,
        EVENT_TYPE,
        1,
        Instant.now(),
        new VerificationCodeIssuedEvent.Payload(
            email, fullName, purpose.name(), code, expiresAt));

    // The row is still managed by Hibernate, so this change is saved with the transaction
    row.attachPayload(jsonMapper.writeValueAsString(event));
  }
}
