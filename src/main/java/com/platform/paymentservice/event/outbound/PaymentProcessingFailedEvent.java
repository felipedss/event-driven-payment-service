package com.platform.paymentservice.event.outbound;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentProcessingFailedEvent {

  private String orderId;
  private String reason;
}
