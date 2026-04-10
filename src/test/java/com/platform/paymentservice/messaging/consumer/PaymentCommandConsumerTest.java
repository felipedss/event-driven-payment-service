package com.platform.paymentservice.messaging.consumer;

import static org.mockito.Mockito.verify;

import com.platform.paymentservice.event.inbound.ProcessPaymentCommand;
import com.platform.paymentservice.service.PaymentService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

@ExtendWith(MockitoExtension.class)
class PaymentCommandConsumerTest {

  @Mock private PaymentService paymentService;
  @Mock private Acknowledgment ack;
  @InjectMocks private PaymentCommandConsumer consumer;

  @Test
  void handleProcessPayment_delegatesToPaymentService() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setProductId("prod-1");
    command.setQuantity(2);
    command.setAmount(new BigDecimal("20.00"));

    consumer.handleProcessPayment(command, ack);

    verify(paymentService).processPayment(command);
    verify(ack).acknowledge();
  }
}
