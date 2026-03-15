package com.platform.paymentservice.event.inbound;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProcessPaymentCommand {
  private String orderId;
  private String productId;
  private int quantity;
  private BigDecimal amount;
}
