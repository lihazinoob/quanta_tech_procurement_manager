package com.quantatechnologies.notification_service.services;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.quantatechnologies.notification_service.config.RabbitConfig;
import com.quantatechnologies.notification_service.entities.ProcessedEvents;
import com.quantatechnologies.notification_service.events.VerificationCodeIssuedEvent;
import com.quantatechnologies.notification_service.repositories.ProcessedEventsRepository;

@Service
public class VerificationCodeListenerService {
  private static final Logger log = LoggerFactory.getLogger(VerificationCodeListenerService.class);

  private final VerificationEmailSendingService emailSendingService;
  private final ProcessedEventsRepository processedEventsRepository;

  public VerificationCodeListenerService(
    VerificationEmailSendingService emailSendingService,
    ProcessedEventsRepository processedEventsRepository
  ) {
    this.emailSendingService = emailSendingService;
    this.processedEventsRepository = processedEventsRepository;
  }

  // Returning normally acks the message. Throwing rejects it.
  @RabbitListener(queues = RabbitConfig.QUEUE)
  public void onVerificationCodeIssued(VerificationCodeIssuedEvent event) {
    
    // A code that has already expired is useless, so skip the email
    if (event.payload().expiresAt().isBefore(Instant.now())) {
      log.warn("Skipping expired code, eventId={}", event.eventId());
      return;
    }


    // another check againts the 'processed_events' table
    if(processedEventsRepository.existsById(event.eventId())){
      log.info("Duplicate event ignored, eventId={}", event.eventId());
      return;
    }

    // now use the sending service to send the email with the verification code
    emailSendingService.send(event.payload());

    // now need to save the event in the 'processed_events' table
    try{
      processedEventsRepository.save(
        new ProcessedEvents(
          event.eventId(), 
          event.eventType()
        )
      );
    }catch(DataIntegrityViolationException e){
      log.info("Event was recorded by another consumer, eventId={}", event.eventId());
    }
    
    log.info("Verification email sent, eventId={}", event.eventId());
  }
}
