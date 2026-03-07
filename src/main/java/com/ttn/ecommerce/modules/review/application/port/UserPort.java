package com.ttn.ecommerce.modules.review.application.port;

import java.util.UUID;

public interface UserPort {

  UserSnapshot getUser(UUID userId);

  record UserSnapshot(
    UUID   userId,
    String fullName
  ) {}
}