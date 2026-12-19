package com.quantatechnologies.identity_service.controllers.register;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quantatechnologies.identity_service.dto.register.RegistrationInitiationRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class RegistrationInitiationController {
  
  @PostMapping("/initiate-register")
  public ResponseEntity<?> initiateRegistration(
    HttpServletRequest httpRequest,

    @RequestHeader("X-Device-Type")
    String deviceType,
    
    @Valid
    @RequestBody
    RegistrationInitiationRequest request
  ){

    // read the ip address using the http connection established between the client and server
    String ipAddress = httpRequest.getRemoteAddr();

    // Now read the incoming request from the API body
    String fullName = request.fullName();
    String email = request.email();
    String userRole = request.role();


    System.out.println("Full Name: " + fullName);
    System.out.println("Email: " + email);
    System.out.println("Account Type: " + userRole);

    // 202: the request is accepted, but the account is not created yet.
    // Validation failures never reach this point, GlobalExceptionHandler answers them.
    return ResponseEntity
      .accepted()
      .body(Map.of("message",
        "If this email can be registered, a verification code has been sent."));
  }
}
