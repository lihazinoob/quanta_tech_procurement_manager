// events are normally the contract between "Services"

// VerificationCodeIssuedEvent is the contract between 
// "identity-service" and "notification-service" to send verification code needed for authentication flow

package com.quantatechnologies.notification_service.events;

import java.time.Instant;
import java.util.UUID;

public record VerificationCodeIssuedEvent(
  UUID eventId,
  String eventType,
  int eventVersion,
  Instant occurredAt,
  Payload payload
) {
  
  public record Payload(
    String recipientEmail,
    String recipientName,
    String purpose,
    String code,
    Instant expiresAt 
  ) {

    @Override
    public String toString(){
      return "Payload[purpose=" + purpose + "]";
    }
  }

}