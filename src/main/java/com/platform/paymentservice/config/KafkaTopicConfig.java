package com.platform.paymentservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

  @Value("${kafka.dlq.partitions}")
  private int dlqPartitions;

  @Value("${kafka.dlq.replicas}")
  private int dlqReplicas;

  @Bean
  public NewTopic paymentProcessDlq() {
    return TopicBuilder.name("order.payment.process.DLQ")
        .partitions(dlqPartitions)
        .replicas(dlqReplicas)
        .build();
  }
}
