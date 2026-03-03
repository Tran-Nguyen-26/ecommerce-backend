package com.ttn.ecommerce.modules.payment.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.payment.domain.PaymentEvent;

@Repository
public interface PaymentEventJpaRepository extends JpaRepository<PaymentEvent, UUID> {

  List<PaymentEvent> findAllByPaymentIdOrderByCreatedAtAsc(UUID paymentId);
}