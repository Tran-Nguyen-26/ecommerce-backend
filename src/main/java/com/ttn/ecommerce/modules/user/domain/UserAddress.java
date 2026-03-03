package com.ttn.ecommerce.modules.user.domain;

import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_addresses")
@Getter 
@Setter
@NoArgsConstructor
public class UserAddress extends BaseEntity {

  @Column(name = "user_id", nullable = false)
  private UUID userId;          // soft ref — không @ManyToOne cross-module

  @Column(name = "full_name", nullable = false)
  private String fullName;

  @Column(nullable = false)
  private String phone;

  private String province;
  private String district;
  private String ward;
  private String street;

  @Column(name = "is_default", nullable = false)
  private boolean isDefault = false;
}