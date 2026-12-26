package com.quantatechnologies.identity_service.events;

import java.time.Instant;
import java.util.UUID;

import com.quantatechnologies.identity_service.enums.VerificationPurpose;

// Internal announcement: "a code was created". Never leaves this service.
public record VerificationCodeCreated(
    UUID userId,
    String email,
    String fullName,
    VerificationPurpose purpose,
    String code,
    Instant expiresAt) {

  // Keep the plain code and personal data out of logs
  @Override
  public String toString() {
    return "VerificationCodeCreated[userId=" + userId + ", purpose=" + purpose + "]";
  }
}
