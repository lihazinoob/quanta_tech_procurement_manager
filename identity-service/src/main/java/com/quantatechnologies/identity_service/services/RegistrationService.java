package com.quantatechnologies.identity_service.services;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quantatechnologies.identity_service.dto.register.RegistrationInitiationRequest;
import com.quantatechnologies.identity_service.entities.Role;
import com.quantatechnologies.identity_service.entities.User;
import com.quantatechnologies.identity_service.entities.VerificationCode;
import com.quantatechnologies.identity_service.enums.UserStatus;
import com.quantatechnologies.identity_service.enums.VerificationPurpose;
import com.quantatechnologies.identity_service.events.VerificationCodeCreated;
import com.quantatechnologies.identity_service.repositories.RoleRepository;
import com.quantatechnologies.identity_service.repositories.UserRepository;
import com.quantatechnologies.identity_service.repositories.VerificationCodeRepository;
import com.quantatechnologies.identity_service.security.VerificationCodeGenerator;
import com.quantatechnologies.identity_service.security.VerificationCodeHasher;

@Service
public class RegistrationService {

  private final RoleRepository roleRepository;
  private final UserRepository userRepository;
  private final VerificationCodeRepository verificationCodeRepository;
  private final VerificationCodeGenerator codeGenerator;
  private final VerificationCodeHasher codeHasher;
  private final Duration codeTtl;
  private final ApplicationEventPublisher events;

  public RegistrationService(
    RoleRepository roleRepository,
    UserRepository userRepository,
    VerificationCodeRepository verificationCodeRepository,
    VerificationCodeGenerator codeGenerator,
    VerificationCodeHasher codeHasher,
    @Value("${app.verification.code-ttl}") Duration codeTtl,
    ApplicationEventPublisher events
  ){
    this.roleRepository = roleRepository;
    this.userRepository = userRepository;
    this.verificationCodeRepository = verificationCodeRepository;
    this.codeGenerator = codeGenerator;
    this.codeHasher = codeHasher;
    this.codeTtl = codeTtl;
    this.events = events;
  }

  @Transactional
  public void initiateRegistration(RegistrationInitiationRequest request){

    // based on the API request, we find the 'Role' from the database
    Role role = roleRepository.findByCode(request.role())
                .filter(Role::isSelfAssignable)
                .orElseThrow(() -> new IllegalStateException("Role cannot be self Assigned"));

    User user = userRepository.findByEmail(request.email()).orElse(null);

    if(user == null){

      // did not find that email in the database, create a new user
      user = new User(request.email(), request.fullName());
      user.addRole(role);
      userRepository.save(user);
    }
    else if(user.getStatus() == UserStatus.PENDING_VERIFICATION){
      user.updatePendingDetails(request.fullName(), role);
    }
    else if(user.getStatus() != UserStatus.PENDING_PASSWORD){
      // ACTIVE, SUSPENDED or DEACTIVATED: the account already exists.
      // Do nothing, and answer exactly like a success so nobody can probe emails.
      return;
    }

    // call the revoke function to revoke the previous verification code (if already created)
    verificationCodeRepository.revokeLive(user.getId(), VerificationPurpose.SIGN_UP, Instant.now());

    // now create a new code
    String code = codeGenerator.generate();
    // hash the code
    String hashedCode = codeHasher.hash(user.getId(), VerificationPurpose.SIGN_UP, code);

    Instant expiresAt = Instant.now().plus(codeTtl);

    // now save the verification code in the database
    verificationCodeRepository.save(new VerificationCode(
      user.getId(),
      VerificationPurpose.SIGN_UP,
      hashedCode,
      expiresAt
    ));

    // Only an announcement inside the transaction. VerificationCodePublisher
    // sends it to RabbitMQ after the commit.
    events.publishEvent(new VerificationCodeCreated(
      user.getId(),
      user.getEmail(),
      user.getFullName(),
      VerificationPurpose.SIGN_UP,
      code,
      expiresAt
    ));
  }
}
