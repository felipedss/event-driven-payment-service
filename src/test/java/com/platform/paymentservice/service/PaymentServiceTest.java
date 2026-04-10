package com.platform.paymentservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.platform.paymentservice.event.inbound.ProcessPaymentCommand;
import com.platform.paymentservice.event.outbound.PaymentProcessedEvent;
import com.platform.paymentservice.event.outbound.PaymentProcessingFailedEvent;
import com.platform.paymentservice.exception.PaymentNotFoundException;
import com.platform.paymentservice.messaging.producer.KafkaProducerService;
import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentStatus;
import com.platform.paymentservice.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

  @Mock private PaymentRepository paymentRepository;
  @Mock private KafkaProducerService kafkaProducer;
  @InjectMocks private PaymentService paymentService;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(
        paymentService, "topicPaymentProcessed", "order.payment.processed");
    ReflectionTestUtils.setField(paymentService, "topicPaymentFailed", "order.payment.failed");
  }

  @Test
  void processPayment_savesPaymentAndPublishesProcessedEvent_whenAmountIsValid() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setProductId("prod-1");
    command.setQuantity(2);
    command.setAmount(new BigDecimal("20.00"));

    when(paymentRepository.findByOrderId("order-1")).thenReturn(Optional.empty());
    when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    paymentService.processPayment(command);

    ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
    verify(paymentRepository).save(paymentCaptor.capture());
    assertThat(paymentCaptor.getValue().getStatus()).isEqualTo(PaymentStatus.PROCESSED);

    ArgumentCaptor<PaymentProcessedEvent> eventCaptor =
        ArgumentCaptor.forClass(PaymentProcessedEvent.class);
    verify(kafkaProducer).send(eq("order.payment.processed"), eq("order-1"), eventCaptor.capture());
    assertThat(eventCaptor.getValue().getOrderId()).isEqualTo("order-1");
    assertThat(eventCaptor.getValue().getProductId()).isEqualTo("prod-1");
  }

  @Test
  void processPayment_savesPaymentAndPublishesFailedEvent_whenAmountIsZero() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setProductId("prod-1");
    command.setQuantity(1);
    command.setAmount(BigDecimal.ZERO);

    when(paymentRepository.findByOrderId("order-1")).thenReturn(Optional.empty());
    when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    paymentService.processPayment(command);

    ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
    verify(paymentRepository).save(paymentCaptor.capture());
    assertThat(paymentCaptor.getValue().getStatus()).isEqualTo(PaymentStatus.FAILED);

    ArgumentCaptor<PaymentProcessingFailedEvent> eventCaptor =
        ArgumentCaptor.forClass(PaymentProcessingFailedEvent.class);
    verify(kafkaProducer).send(eq("order.payment.failed"), eq("order-1"), eventCaptor.capture());
    assertThat(eventCaptor.getValue().getReason()).contains("Invalid payment amount");
  }

  @Test
  void processPayment_savesPaymentAndPublishesFailedEvent_whenAmountIsNull() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setProductId("prod-1");
    command.setQuantity(1);
    command.setAmount(null);

    when(paymentRepository.findByOrderId("order-1")).thenReturn(Optional.empty());
    when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    paymentService.processPayment(command);

    verify(kafkaProducer)
        .send(eq("order.payment.failed"), eq("order-1"), any(PaymentProcessingFailedEvent.class));
  }

  @Test
  void processPayment_skipsDuplicate_whenPaymentAlreadyExistsForOrder() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setAmount(new BigDecimal("20.00"));

    when(paymentRepository.findByOrderId("order-1"))
        .thenReturn(
            Optional.of(
                Payment.builder().orderId("order-1").status(PaymentStatus.PROCESSED).build()));

    paymentService.processPayment(command);

    verify(paymentRepository, never()).save(any());
    verify(kafkaProducer, never()).send(any(), any(), any());
  }

  @Test
  void getByOrderId_returnsPayment_whenFound() {
    Payment payment = Payment.builder().orderId("order-1").status(PaymentStatus.PROCESSED).build();
    when(paymentRepository.findByOrderId("order-1")).thenReturn(Optional.of(payment));

    assertThat(paymentService.getByOrderId("order-1")).isEqualTo(payment);
  }

  @Test
  void getByOrderId_throwsException_whenNotFound() {
    when(paymentRepository.findByOrderId("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> paymentService.getByOrderId("missing"))
        .isInstanceOf(PaymentNotFoundException.class)
        .hasMessageContaining("missing");
  }
}
