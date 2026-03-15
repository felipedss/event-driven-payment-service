package com.platform.paymentservice.controller;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @GetMapping("/{orderId}")
  public ResponseEntity<Payment> getPayment(@PathVariable String orderId) {
    return ResponseEntity.ok(paymentService.getByOrderId(orderId));
  }
}
