
package com.sope.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderAnalyticsTest {

    private OrderAnalytics analytics;
    private List<Order> orders;

    @BeforeEach
    void setUp() {

        analytics = new OrderAnalytics();

        orders = List.of(
                new Order(101L,
                        new BigDecimal("1500.00"),
                        OrderStatus.PAID),

                new Order(102L,
                        new BigDecimal("2500.00"),
                        OrderStatus.CREATED),

                new Order(103L,
                        new BigDecimal("3500.00"),
                        OrderStatus.PAID),

                new Order(104L,
                        new BigDecimal("1000.00"),
                        OrderStatus.CANCELLED)
        );
    }

    @Test
    void shouldFindOrdersByStatus() {

        List<Order> result =
                analytics.findByStatus(
                        orders, OrderStatus.PAID);

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .allMatch(o ->
                        o.status() == OrderStatus.PAID));
    }

    @Test
    void shouldCalculateTotalForStatus() {

        BigDecimal result =
                analytics.calculateTotal(
                        orders, OrderStatus.PAID);

        assertEquals(
                0,
                new BigDecimal("5000.00").compareTo(result)
        );
    }

    @Test
    void shouldCountOrdersByStatus() {

        Map<OrderStatus, Long> result =
                analytics.countByStatus(orders);

        assertEquals(2L,
                result.get(OrderStatus.PAID));

        assertEquals(1L,
                result.get(OrderStatus.CREATED));

        assertEquals(1L,
                result.get(OrderStatus.CANCELLED));
    }

    @Test
    void shouldFindOrdersAboveThreshold() {

        List<Long> result =
                analytics.findOrderIdsAbove(
                        orders,
                        new BigDecimal("2000.00"));

        assertEquals(
                List.of(102L, 103L),
                result
        );
    }

    @Test
    void shouldHandleEmptyOrders() {

        List<Order> emptyOrders = List.of();

        assertTrue(analytics.findByStatus(
                emptyOrders, OrderStatus.PAID).isEmpty());

        assertEquals(
                0,
                analytics.calculateTotal(
                        emptyOrders,
                        OrderStatus.PAID
                ).compareTo(BigDecimal.ZERO)
        );

        assertTrue(analytics.countByStatus(
                emptyOrders).isEmpty());

        assertTrue(analytics.findOrderIdsAbove(
                emptyOrders,
                BigDecimal.ZERO).isEmpty());
    }

    @Test
    void shouldNotModifyOriginalOrders() {

        int originalSize = orders.size();

        analytics.findByStatus(orders, OrderStatus.PAID);
        analytics.calculateTotal(orders, OrderStatus.PAID);
        analytics.countByStatus(orders);

        assertEquals(originalSize, orders.size());
    }

    @Test
    void shouldExcludeOrdersEqualToThreshold() {

        List<Long> result =
                analytics.findOrderIdsAbove(
                        orders,
                        new BigDecimal("1500.00"));

        assertFalse(result.contains(101L));
    }
}
