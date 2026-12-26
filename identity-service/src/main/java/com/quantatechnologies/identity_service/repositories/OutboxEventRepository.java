package com.quantatechnologies.identity_service.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import com.quantatechnologies.identity_service.entities.OutboxEvent;
import com.quantatechnologies.identity_service.enums.OutboxStatus;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

  // Returns the oldest rows with the given status (the relay asks for PENDING).
  // It locks the rows it returns. "-2" means SKIP LOCKED: if another instance of the
  // service already holds a row, this query skips it instead of waiting.
  // The lock is released when the surrounding transaction ends, so call this inside one.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
  List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status, Limit limit);

  // Cleanup: removes rows that were published, expired or failed before the given time.
  // Rows that are still PENDING have no processed_at, so they are never deleted.
  // Also needs a transaction.
  @Modifying
  @Query("delete from OutboxEvent e where e.processedAt is not null and e.processedAt < :before")
  int deleteProcessedBefore(@Param("before") Instant before);
}
