package com.quantatechnologies.identity_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.quantatechnologies.identity_service.enums.VerificationPurpose;
import com.quantatechnologies.identity_service.security.VerificationCodeGenerator;
import com.quantatechnologies.identity_service.security.VerificationCodeHasher;

public class VerificationCodeTest {
  
  // first need to generate the verification Code using the VerificationCode class
  private final VerificationCodeGenerator generator = new VerificationCodeGenerator(); 

  private final VerificationCodeHasher hasher = new VerificationCodeHasher("test-only-secret-that-is-long-enough-123");

  @Test
  void codeIsAlwaysSixDigit(){
    for(int i = 0; i< 1000; i++){
      assertTrue(generator.generate().matches("\\d{6}"));
    }
  }

  @Test
  void doesHashMatches(){
    UUID userID = UUID.randomUUID();
    String hashedCode = hasher.hash(userID, VerificationPurpose.SIGN_UP, "123456");

    assertEquals(64, hashedCode.length());
    assertTrue(hasher.matches(userID, VerificationPurpose.SIGN_UP, "123456", hashedCode));
    assertFalse(hasher.matches(userID, VerificationPurpose.SIGN_UP, "123457", hashedCode));
    assertFalse(hasher.matches(UUID.randomUUID(), VerificationPurpose.SIGN_UP, "123456", hashedCode));
  }
}