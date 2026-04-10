package com.platform.paymentservice.service;

import com.platform.paymentservice.event.inbound.ProcessPaymentCommand;
import com.platform.paymentservice.event.outbound.PaymentProcessedEvent;
import com.platform.paymentservice.event.outbound.PaymentProcessingFailedEvent;
import com.platform.paymentservice.exception.PaymentNotFoundException;
import com.platform.paymentservice.messaging.producer.KafkaProducerService;
import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentStatus;
import com.platform.paymentservice.repository.PaymentRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

  @Value("${topics.payment.processed}")
  private String topicPaymentProcessed;

  @Value("${topics.payment.failed}")
  private String topicPaymentFailed;

  private final PaymentRepository paymentRepository;
  private final KafkaProducerService kafkaProducer;

  public void processPayment(ProcessPaymentCommand command) {
    if (paymentRepository.findByOrderId(command.getOrderId()).isPresent()) {
      log.warn(
          "Payment already processed for orderId={}, skipping duplicate", command.getOrderId());
      return;
    }

    if (command.getAmount() == null || command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
      log.warn(
          "Invalid payment amount for orderId={}: amount={}",
          command.getOrderId(),
          command.getAmount());

      Payment payment =
          Payment.builder()
              .orderId(command.getOrderId())
              .productId(command.getProductId())
              .quantity(command.getQuantity())
              .amount(command.getAmount())
              .status(PaymentStatus.FAILED)
              .failureReason("Invalid payment amount: " + command.getAmount())
              .build();
      paymentRepository.save(payment);

      kafkaProducer.send(
          topicPaymentFailed,
          command.getOrderId(),
          new PaymentProcessingFailedEvent(
              command.getOrderId(), "Invalid payment amount: " + command.getAmount()));
      return;
    }

    Payment payment =
        Payment.builder()
            .orderId(command.getOrderId())
            .productId(command.getProductId())
            .quantity(command.getQuantity())
            .amount(command.getAmount())
            .status(PaymentStatus.PROCESSED)
            .build();
    paymentRepository.save(payment);
    log.info(
        "Payment processed for orderId={}, amount={}", command.getOrderId(), command.getAmount());

    kafkaProducer.send(
        topicPaymentProcessed,
        command.getOrderId(),
        new PaymentProcessedEvent(command.getOrderId(), command.getProductId()));
  }

  public Payment getByOrderId(String orderId) {
    return paymentRepository
        .findByOrderId(orderId)
        .orElseThrow(() -> new PaymentNotFoundException(orderId));
  }
}
