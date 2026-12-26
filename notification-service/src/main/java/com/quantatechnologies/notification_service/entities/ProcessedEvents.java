package com.quantatechnologies.notification_service.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

// One row = "this event has already been handled"
@Entity
@Table(name = "processed_events")
public class ProcessedEvents implements Persistable<UUID> {

  // The id is the eventId from the message, so we set it ourselves
  @Id
  @Column(name = "event_id")
  private UUID eventId;

  @Column(name = "event_type", nullable = false, length = 64)
  private String eventType;

  @CreationTimestamp
  @Column(name = "processed_at", nullable = false, updatable = false)
  private Instant processedAt;

  // Because we assign the id ourselves, Spring Data cannot tell a new row from an old one.
  // This flag tells it, so save() runs a plain INSERT instead of "select, then insert".
  @Transient
  private boolean isNew = true;

  protected ProcessedEvents() {}

  public ProcessedEvents(UUID eventId, String eventType) {
    this.eventId = eventId;
    this.eventType = eventType;
  }

  @Override
  public UUID getId() {
    return eventId;
  }

  @Override
  public boolean isNew() {
    return isNew;
  }

  @PostPersist
  @PostLoad
  void markNotNew() {
    this.isNew = false;
  }
}
