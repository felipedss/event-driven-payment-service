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

@ExtendWith(MockitoExtension.class)
class PaymentCommandConsumerTest {

  @Mock private PaymentService paymentService;
  @InjectMocks private PaymentCommandConsumer consumer;

  @Test
  void handleProcessPayment_delegatesToPaymentService() {
    ProcessPaymentCommand command = new ProcessPaymentCommand();
    command.setOrderId("order-1");
    command.setProductId("prod-1");
    command.setQuantity(2);
    command.setAmount(new BigDecimal("20.00"));

    consumer.handleProcessPayment(command);

    verify(paymentService).processPayment(command);
  }
}
