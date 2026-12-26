package com.quantatechnologies.identity_service.enums;

public enum OutboxStatus {
  PENDING,    // waiting to be published
  PUBLISHED,  // the broker confirmed it
  EXPIRED,    // too old to be useful, never sent
  FAILED      // cannot be sent at all (for example it cannot be decrypted)
}
