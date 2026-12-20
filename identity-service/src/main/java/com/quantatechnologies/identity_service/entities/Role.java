package com.quantatechnologies.identity_service.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roles")
public class Role{
  @Id
  private Short id;

  @Column(nullable = false,unique = true,length = 32)
  private String code;

  @Column(name = "self_assignable", nullable = false)
  private boolean selfAssignable;

  protected Role() {} // required by JPA

  public Short getID(){
    return id;
  }

  public String getCode(){
    return code;
  }

  public boolean isSelfAssignable(){
    return selfAssignable;
  }
}