package com.quantatechnologies.identity_service.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.quantatechnologies.identity_service.enums.VerificationPurpose;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "verification_codes")
public class VerificationCode {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private VerificationPurpose purpose;

  @JdbcTypeCode(SqlTypes.CHAR) // the column is char(64), not varchar
  @Column(name = "code_hash", nullable = false, length = 64)
  private String codeHash;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "attempt_count", nullable = false)
  private short attemptCount = 0;

  @Column(name = "max_attempts", nullable = false)
  private short maxAttempts = 5;

  @Column(name = "used_at")
  private Instant usedAt;

  @Column(name = "revoked_at")
  private Instant revokedAt;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  protected VerificationCode() {} // required by JPA

  public VerificationCode(UUID userId, VerificationPurpose purpose,
                          String codeHash, Instant expiresAt) {
    this.userId = userId;
    this.purpose = purpose;
    this.codeHash = codeHash;
    this.expiresAt = expiresAt;
  }
}
