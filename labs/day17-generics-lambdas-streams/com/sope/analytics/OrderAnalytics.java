
package com.sope.analytics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class OrderAnalytics {

    // 1. Filter orders by status
    public List<Order> findByStatus(
            List<Order> orders,
            OrderStatus status) {

        Objects.requireNonNull(orders);
        Objects.requireNonNull(status);

        return orders.stream()
                .filter(order -> order.status() == status)
                .toList();
    }

    // 2. Calculate total amount for a particular status
    public BigDecimal calculateTotal(
            List<Order> orders,
            OrderStatus status) {

        Objects.requireNonNull(orders);
        Objects.requireNonNull(status);

        return orders.stream()
                .filter(order -> order.status() == status)
                .map(Order::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 3. Count orders grouped by status
    public Map<OrderStatus, Long> countByStatus(
            List<Order> orders) {

        Objects.requireNonNull(orders);

        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::status,
                        Collectors.counting()
                ));
    }

    // 4. Find IDs of orders above a given threshold
    public List<Long> findOrderIdsAbove(
            List<Order> orders,
            BigDecimal threshold) {

        Objects.requireNonNull(orders);
        Objects.requireNonNull(threshold);

        return orders.stream()
                .filter(order ->
                        order.total().compareTo(threshold) > 0)
                .map(Order::id)
                .toList();
    }
}
