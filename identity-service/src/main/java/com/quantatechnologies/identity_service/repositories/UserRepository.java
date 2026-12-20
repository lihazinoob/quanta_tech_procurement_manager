package com.quantatechnologies.identity_service.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quantatechnologies.identity_service.entities.User;

public interface UserRepository extends JpaRepository<User,UUID>{
  Optional<User> findByEmail(String email);
}
