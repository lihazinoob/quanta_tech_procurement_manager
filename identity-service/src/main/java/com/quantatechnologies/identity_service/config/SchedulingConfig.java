package com.quantatechnologies.identity_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// Turns on @Scheduled methods. Without it, the outbox relay never runs.
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
