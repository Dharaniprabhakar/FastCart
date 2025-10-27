package com.example.inventory.service;

import com.example.inventory.entity.Inventory;
import com.example.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryRepository inventoryRepository;

    public void decreaseStock(String productName, int quantity) {
        Inventory inventory = inventoryRepository.findByProductName(productName)
                .orElseGet(() -> {
                    log.warn("❗Product not found in inventory, creating new: {}", productName);
                    return inventoryRepository.save(
                            Inventory.builder().productName(productName).stock(10).build()
                    );
                });

        if (inventory.getStock() >= quantity) {
            inventory.setStock(inventory.getStock() - quantity);
            inventoryRepository.save(inventory);
            log.info("✅ Stock updated for {}: new stock = {}", productName, inventory.getStock());
        } else {
            log.warn("⚠️ Not enough stock for {}. Available: {}, Requested: {}",
                     productName, inventory.getStock(), quantity);
        }
    }
}
