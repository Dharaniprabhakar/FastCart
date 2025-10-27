package com.example.billing.kafka;

import com.example.billing.entity.Invoice;
import com.example.billing.repo.InvoiceRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillingConsumer {

    private final InvoiceRepo invoiceRepo;

    @KafkaListener(topics = "order_topic", groupId = "billing-service-group")
    public void consume(String message) {
        try {
            log.info("💰 Billing Service received message: {}", message);

            // Extract order ID using regex or simple parse
            long orderId = extractOrderId(message);

            // Create invoice
            Invoice invoice = new Invoice();
            invoice.setOrderId(orderId);
            invoice.setTotalPrice(Math.random() * 5000 + 500); // fake billing amount
            invoice.setStatus("PAID");

            invoiceRepo.save(invoice);
            log.info("✅ Invoice created for Order ID: {}", orderId);

        } catch (Exception e) {
            log.error("❌ Failed to process billing message: {}", message, e);
        }
    }

    private long extractOrderId(String message) {
        // Example message: "New Order Created: 1 | Product: USB-C Charger | Qty: 2"
        String[] parts = message.split(":");
        if (parts.length < 2) throw new IllegalArgumentException("Invalid message format: " + message);
        String idPart = parts[1].split("\\|")[0].trim();
        return Long.parseLong(idPart);
    }
}
