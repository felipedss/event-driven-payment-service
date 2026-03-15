package com.platform.paymentservice.repository;

import com.platform.paymentservice.model.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {

  Optional<Payment> findByOrderId(String orderId);
}
