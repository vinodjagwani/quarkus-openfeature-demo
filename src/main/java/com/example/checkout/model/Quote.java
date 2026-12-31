package com.example.checkout.model;

import java.math.BigDecimal;

public record Quote(
        String customerId,
        String checkoutFlow,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal shipping,
        BigDecimal total,
        String currency) {
}
