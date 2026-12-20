package com.quantatechnologies.identity_service.entities;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.quantatechnologies.identity_service.enums.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "users")
public class User {
  
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true, length = 320)
  private String email;

  @Column(name = "full_name", nullable = false, length = 150)
  private String fullName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private UserStatus status = UserStatus.PENDING_VERIFICATION;

  @Column(name = "email_verified_at")
  private Instant emailVerifiedAt;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Version
  private long version;

  @ManyToMany
  @JoinTable(
      name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new HashSet<>();

  protected User() {} // required by JPA

  // Constructor function (notice which parameters are defined to create the User Object)
  public User(String email, String fullName) {
    this.email = email;
    this.fullName = fullName;
  }

  public void addRole(Role role) { 
    roles.add(role); 
  }

  public UUID getId() { 
    return id;
  }
  public String getEmail() { 
    return email; 
  }
  public String getFullName() { 
    return fullName; 
  }
  public UserStatus getStatus() { 
    return status; 
  }

  // An unverified user may submit the form again with different details
  public void updatePendingDetails(String fullName, Role role) {
    this.fullName = fullName;
    this.roles.clear();
    this.roles.add(role);
  }
}
