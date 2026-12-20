package com.quantatechnologies.identity_service.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.quantatechnologies.identity_service.enums.VerificationPurpose;

@Component
public class VerificationCodeHasher {

  private static final String ALGORITHM = "HmacSHA256";

  private final SecretKeySpec key;

  public VerificationCodeHasher(@Value("${app.verification.hmac-secret}") String secret) {
    if (secret.length() < 32) {
      throw new IllegalStateException("The HMAC secret must be at least 32 characters");
    }
    this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
  }

  public String hash(UUID userId, VerificationPurpose purpose, String code) {
    try {
      Mac mac = Mac.getInstance(ALGORITHM);
      mac.init(key);
      String input = userId + ":" + purpose + ":" + code;
      byte[] result = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(result); // 64 characters, fits char(64)
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("Could not hash the verification code", e);
    }
  }

  // Used later by the verify-code endpoint
  public boolean matches(UUID userId, VerificationPurpose purpose, String code, String storedHash) {
    return MessageDigest.isEqual(
        hash(userId, purpose, code).getBytes(StandardCharsets.UTF_8),
        storedHash.getBytes(StandardCharsets.UTF_8));
  }
}
