package com.quantatechnologies.notification_service.services;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.quantatechnologies.notification_service.events.VerificationCodeIssuedEvent.Payload;

@Service
public class VerificationEmailSendingService {
  private final JavaMailSender mailSender;
  private final String from;

  public VerificationEmailSendingService(
    JavaMailSender mailSender,
    
    @Value("${app.mail.from}")
    String from
  ){
    this.mailSender = mailSender;
    this.from = from;
  }

  public void send(Payload payload){

    long minutes = (Duration.between(Instant.now(), payload.expiresAt()).toSeconds() + 59) / 60;
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(payload.recipientEmail());
    message.setSubject("Your Verification Code");
    message.setText("""
        Hello %s,

        Your verification code is %s.
        It expires in %d minutes.

        If you did not ask for this, ignore this email.
        """.formatted(payload.recipientName(), payload.code(), minutes));
    
    mailSender.send(message);
  }


}
