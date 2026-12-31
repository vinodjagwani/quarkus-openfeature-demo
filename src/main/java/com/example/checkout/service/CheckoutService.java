package com.example.checkout.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.enterprise.context.ApplicationScoped;

import com.example.checkout.flag.CheckoutFlags;
import com.example.checkout.model.Customer;
import com.example.checkout.model.Quote;

@ApplicationScoped
public class CheckoutService {

    private static final String CURRENCY = "USD";
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("5.00");
    private static final BigDecimal FREE_SHIPPING = new BigDecimal("0.00");

    private final CheckoutFlags flags;

    public CheckoutService(final CheckoutFlags flags) {
        this.flags = flags;
    }

    public Quote quote(final Customer customer, final BigDecimal amount) {
        final BigDecimal subtotal = amount.setScale(2, RoundingMode.HALF_UP);
        final BigDecimal discount = calculateDiscount(customer, subtotal);
        final BigDecimal shipping = calculateShipping();
        return buildQuote(customer, subtotal, discount, shipping);
    }

    private BigDecimal calculateDiscount(final Customer customer, final BigDecimal subtotal) {
        return subtotal.multiply(BigDecimal.valueOf(flags.discountPercent(customer)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateShipping() {
        return flags.isFreeShipping() ? FREE_SHIPPING : STANDARD_SHIPPING;
    }

    private Quote buildQuote(final Customer customer, final BigDecimal subtotal, final BigDecimal discount,
            final BigDecimal shipping) {
        return new Quote(customer.id(), flags.checkoutFlow(customer), subtotal, discount, shipping,
                subtotal.subtract(discount).add(shipping), CURRENCY);
    }
}
