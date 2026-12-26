package com.quantatechnologies.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String EXCHANGE = "identity.events";
  public static final String QUEUE = "notification.verification-code-email";
  public static final String ROUTING_KEY = "identity.verification-code.issued";

  // dead-letter side
  public static final String DLX = "identity.events.dlx";
  public static final String DLQ = "notification.verification-code-email.dlq";

  @Bean
  TopicExchange identityEventsExchange() {
    return new TopicExchange(EXCHANGE, true, false); // durable, not auto-deleted
  }

  @Bean
  DirectExchange deadLetterExchange() {
    return new DirectExchange(DLX, true, false);
  }

  @Bean
  Queue deadLetterQueue() {
    return QueueBuilder.durable(DLQ).build();
  }

  @Bean
  Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
    return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DLQ);
  }

  @Bean
  Queue verificationCodeQueue() {
    return QueueBuilder.durable(QUEUE) // survives a broker restart
        .deadLetterExchange(DLX)       // rejected messages are sent here
        .deadLetterRoutingKey(DLQ)     // routing key used on that exchange
        .build();
  }

  @Bean
  Binding verificationCodeBinding(Queue verificationCodeQueue, TopicExchange identityEventsExchange) {
    return BindingBuilder.bind(verificationCodeQueue).to(identityEventsExchange).with(ROUTING_KEY);
  }

  // Turns the JSON body into a Java object
  @Bean
  MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }
}
