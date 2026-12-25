package com.quantatechnologies.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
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

  @Bean
  TopicExchange identityEventsExchange() {
    return new TopicExchange(EXCHANGE, true, false); // durable, not auto-deleted
  }

  @Bean
  Queue verificationCodeQueue() {
    return QueueBuilder.durable(QUEUE).build(); // survives a broker restart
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
