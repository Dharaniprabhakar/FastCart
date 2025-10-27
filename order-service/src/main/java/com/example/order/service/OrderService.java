package com.example.order.service;

import com.example.order.entity.Order;
import com.example.order.kafka.OrderProducer;
import com.example.order.repo.OrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final OrderProducer orderProducer;

    public Order createOrder(Order order) {
        order.setStatus("CREATED");
        Order savedOrder = orderRepo.save(order);

        // ✅ Send structured message
        String eventMessage = String.format(
                "New Order Created: %d | Product: %s | Qty: %d",
                savedOrder.getId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity()
        );

        orderProducer.sendOrderEvent(
        	    String.format("New Order Created: %d | Product: %s | Qty: %d",
        	            savedOrder.getId(),
        	            savedOrder.getProductName(),
        	            savedOrder.getQuantity())
        	);
        return savedOrder;
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }
}
