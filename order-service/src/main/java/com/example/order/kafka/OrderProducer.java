package com.example.order.kafka;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String TOPIC = "order_topic";

    public void sendOrderEvent(String message) {
        log.info("🚀 Sending order event to Kafka: {}", message);
        kafkaTemplate.send(TOPIC, message);
    }
}
