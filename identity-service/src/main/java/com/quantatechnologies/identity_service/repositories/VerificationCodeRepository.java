package com.quantatechnologies.identity_service.repositories;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.quantatechnologies.identity_service.entities.VerificationCode;
import com.quantatechnologies.identity_service.enums.VerificationPurpose;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode,UUID>{
  

  @Modifying
  @Query("""
      update VerificationCode c set c.revokedAt = :now
      where c.userId = :userId and c.purpose = :purpose and c.usedAt is null and c.revokedAt is null 
    """)
  int revokeLive(
    @Param("userId") UUID userId,
    @Param("purpose") VerificationPurpose purpose,
    @Param("now") Instant now
  );
}
