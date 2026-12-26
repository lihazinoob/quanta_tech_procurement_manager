package com.quantatechnologies.identity_service.messaging;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.quantatechnologies.identity_service.entities.OutboxEvent;
import com.quantatechnologies.identity_service.enums.OutboxStatus;
import com.quantatechnologies.identity_service.repositories.OutboxEventRepository;

import tools.jackson.databind.json.JsonMapper;

// Background job that publishes the rows waiting in the outbox table to RabbitMQ
@Component
public class OutboxRelay {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

  private static final int BATCH_SIZE = 20;
  private static final long CONFIRM_TIMEOUT_MS = 5000;
  private static final Duration KEEP_PROCESSED_ROWS = Duration.ofDays(1);

  private final OutboxEventRepository outbox;
  private final JsonMapper jsonMapper;
  private final RabbitTemplate rabbitTemplate;
  private final TransactionTemplate tx;

  public OutboxRelay(OutboxEventRepository outbox, JsonMapper jsonMapper,
      RabbitTemplate rabbitTemplate, TransactionTemplate tx) {
    this.outbox = outbox;
    this.jsonMapper = jsonMapper;
    this.rabbitTemplate = rabbitTemplate;
    this.tx = tx;
  }

  // Runs again 1 second after the previous run finished
  @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
  public void relayPendingEvents() {
    // One transaction per run: the rows stay locked until the run ends
    tx.executeWithoutResult(status -> {
      List<OutboxEvent> batch =
          outbox.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING, Limit.of(BATCH_SIZE));

      for (OutboxEvent row : batch) {
        Instant now = Instant.now();

        if (row.getExpiresAt().isBefore(now)) {
          // The code has expired, so an email with it would only confuse the user
          row.markExpired(now);
          log.warn("Outbox event expired before it could be published, eventId={}", row.getId());
          continue;
        }

        VerificationCodeIssuedEvent event;
        try {
          event = jsonMapper.readValue(row.getPayload(), VerificationCodeIssuedEvent.class);
        } catch (RuntimeException e) {
          // Retrying cannot fix an unreadable payload, so stop trying
          row.markFailed(now);
          log.error("Outbox event cannot be read, eventId={}", row.getId());
          continue;
        }

        try {
          publishAndWaitForConfirm(row, event);
          row.markPublished(Instant.now());
          log.info("Published {}, eventId={}", row.getEventType(), row.getId());
        } catch (AmqpException e) {
          // The broker is probably down. The row stays PENDING for the next run,
          // and the rest of this batch is skipped.
          log.error("Could not publish, will retry. eventId={}, reason={}",
              row.getId(), e.getClass().getSimpleName());
          break;
        }
      }
    });
  }

  // Once an hour, remove old finished rows
  @Scheduled(cron = "0 0 * * * *")
  public void deleteOldRows() {
    Instant before = Instant.now().minus(KEEP_PROCESSED_ROWS);
    Integer deleted = tx.execute(status -> outbox.deleteProcessedBefore(before));
    if (deleted != null && deleted > 0) {
      log.info("Deleted {} old outbox rows", deleted);
    }
  }

  // "Confirm" means the broker tells us it has accepted the message.
  // Without waiting for it, a message could be lost and we would still mark it as sent.
  private void publishAndWaitForConfirm(OutboxEvent row, VerificationCodeIssuedEvent event) {
    rabbitTemplate.invoke(operations -> {
      operations.convertAndSend(
          RabbitConfig.EXCHANGE,
          row.getRoutingKey(),
          event,
          message -> {
            message.getMessageProperties().setMessageId(row.getId().toString());
            return message;
          });
      operations.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
      return true;
    });
  }
}
