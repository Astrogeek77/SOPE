package com.sope.persistence;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Long createOrder(Long customerId,
                            BigDecimal totalAmount) {

        OrderEntity order = new OrderEntity(
                customerId,
                totalAmount,
                OrderStatus.CREATED
        );

        return orderRepository.save(order).getId();
    }

    @Transactional
    public void updateOrderTotal(Long orderId,
                                 BigDecimal newTotal) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        order.setTotalAmount(newTotal);

        // No save() call.
        // The entity is already managed.
        // Hibernate detects the change at flush time.
    }
}               