package com.quantatechnologies.identity_service.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.quantatechnologies.identity_service.enums.OutboxStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

  // Generated when the row is saved. It is also the eventId of the message.
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "event_type", nullable = false, length = 64)
  private String eventType;

  @Column(name = "routing_key", nullable = false, length = 128)
  private String routingKey;

  // The JSON message. It is set to null once the message is no longer needed.
  @Column(columnDefinition = "text")
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private OutboxStatus status = OutboxStatus.PENDING;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  // After this time the message is useless (the verification code has expired)
  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  // When the row was published, expired or failed
  @Column(name = "processed_at")
  private Instant processedAt;

  protected OutboxEvent() {} // required by JPA

  public OutboxEvent(String eventType, String routingKey, Instant expiresAt) {
    this.eventType = eventType;
    this.routingKey = routingKey;
    this.expiresAt = expiresAt;
  }

  public void attachPayload(String payload) {
    this.payload = payload;
  }

  // The broker has the message, so the plain code is no longer needed here
  public void markPublished(Instant now) {
    this.status = OutboxStatus.PUBLISHED;
    this.processedAt = now;
    this.payload = null;
  }

  // Too old to be useful, so it is never sent
  public void markExpired(Instant now) {
    this.status = OutboxStatus.EXPIRED;
    this.processedAt = now;
    this.payload = null;
  }

  // Cannot be sent at all (for example the payload is not valid JSON)
  public void markFailed(Instant now) {
    this.status = OutboxStatus.FAILED;
    this.processedAt = now;
    this.payload = null;
  }

  public UUID getId() { return id; }
  public String getEventType() { return eventType; }
  public String getRoutingKey() { return routingKey; }
  public String getPayload() { return payload; }
  public OutboxStatus getStatus() { return status; }
  public Instant getExpiresAt() { return expiresAt; }
}
