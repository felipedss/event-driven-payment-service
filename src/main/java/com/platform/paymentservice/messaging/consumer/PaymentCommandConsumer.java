package com.platform.paymentservice.messaging.consumer;

import com.platform.paymentservice.event.inbound.ProcessPaymentCommand;
import com.platform.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCommandConsumer {

  private final PaymentService paymentService;

  @KafkaListener(
      topics = "${topics.payment.process}",
      groupId = "${spring.kafka.consumer.group-id}")
  public void handleProcessPayment(ProcessPaymentCommand command, Acknowledgment ack) {
    log.info(
        "Received ProcessPaymentCommand for orderId={}, amount={}",
        command.getOrderId(),
        command.getAmount());
    paymentService.processPayment(command);
    ack.acknowledge();
  }
}
