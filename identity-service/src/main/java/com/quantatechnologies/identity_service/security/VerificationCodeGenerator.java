package com.quantatechnologies.identity_service.security;

import java.security.SecureRandom;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class VerificationCodeGenerator {
  private final SecureRandom random = new SecureRandom();

  public String generate() {
    // %06d keeps leading zeros, so 4821 becomes "004821"
    return String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
  }
}
