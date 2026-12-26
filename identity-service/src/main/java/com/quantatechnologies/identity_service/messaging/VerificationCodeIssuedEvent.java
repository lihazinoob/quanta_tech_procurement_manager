package com.quantatechnologies.identity_service.messaging;

import java.time.Instant;
import java.util.UUID;

// The message format agreed with notification-service. Changing it affects the other service.
public record VerificationCodeIssuedEvent(
    UUID eventId,
    String eventType,
    int eventVersion,
    Instant occurredAt,
    Payload payload) {

  public record Payload(
      String recipientEmail,
      String recipientName,
      String purpose,
      String code,
      Instant expiresAt) {

    @Override
    public String toString() {
      return "Payload[purpose=" + purpose + "]";
    }
  }
}
