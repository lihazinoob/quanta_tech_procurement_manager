package com.quantatechnologies.notification_service.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quantatechnologies.notification_service.entities.ProcessedEvents;


public interface ProcessedEventsRepository extends JpaRepository<ProcessedEvents, UUID> {
}
