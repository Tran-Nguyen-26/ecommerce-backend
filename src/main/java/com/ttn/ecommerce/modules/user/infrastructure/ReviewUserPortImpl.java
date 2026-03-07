package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.review.application.port.UserPort;
import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReviewUserPortImpl implements UserPort {

  private final UserJpaRepository userRepository;

  @Override
  public UserSnapshot getUser(UUID userId) {
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    return new UserSnapshot(
      user.getId(),
      user.getFullName()
    );
  }
}