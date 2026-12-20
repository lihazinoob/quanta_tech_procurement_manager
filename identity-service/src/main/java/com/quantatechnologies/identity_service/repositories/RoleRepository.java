package com.quantatechnologies.identity_service.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quantatechnologies.identity_service.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Short> {
  Optional<Role> findByCode(String code);
}
