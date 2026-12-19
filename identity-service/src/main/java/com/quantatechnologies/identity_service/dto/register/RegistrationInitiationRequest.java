package com.quantatechnologies.identity_service.dto.register;

import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record RegistrationInitiationRequest(
  
  @JsonProperty("full_name")
  @NotBlank(message = "Full Name is required")
  @Size(max = 150, message = "Full Name must be at most 150 characters")
  String fullName,
  
  @NotBlank(message = "Email is required")
  @Email(message = "Email format is invalid")
  @Size(max = 320, message = "Email must be at most 320 characters")
  String email,

  @NotBlank(message = "Role is required")
  @Pattern(regexp = "BUYER|SELLER", message = "Role must be BUYER or SELLER")
  String role
) {
  
  // constructor
  public RegistrationInitiationRequest{
    if(fullName != null){
      fullName = fullName.trim();
    }
    if(email != null){
      email = email.trim().toLowerCase(Locale.ROOT);
    }
    if(role != null){
      role = role.trim().toUpperCase(Locale.ROOT);
    }
  }
} 
