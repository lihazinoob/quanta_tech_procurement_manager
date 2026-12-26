package com.quantatechnologies.identity_service.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String EXCHANGE = "identity.events";
  public static final String VERIFICATION_CODE_ISSUED_KEY = "identity.verification-code.issued";

  // Must match the declaration in notification-service (topic, durable)
  @Bean
  TopicExchange identityEventsExchange() {
    return new TopicExchange(EXCHANGE, true, false);
  }

  // Sends Java objects as JSON
  @Bean
  MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}
