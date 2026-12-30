package com.sope.analytics;

import java.math.BigDecimal;

public record Order(
        Long id,
        BigDecimal total,
        OrderStatus status
) {}