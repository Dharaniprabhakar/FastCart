package com.example.inventory.kafka;

import com.example.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);
    private final InventoryService inventoryService;

    @KafkaListener(topics = "order_topic", groupId = "inventory-service-group")
    public void consume(String message) {
        log.info("📦 Inventory Service received: {}", message);

        try {
            // message pattern: "New Order Created: <id> | Product: <name> | Qty: <qty>"
            String[] parts = message.split("\\|");
            String productPart = parts[1].split(":")[1].trim();
            int qty = Integer.parseInt(parts[2].split(":")[1].trim());
            inventoryService.decreaseStock(productPart, qty);
        } catch (Exception e) {
            log.error("❌ Failed to parse message: {}", message, e);
        }
    }
}
