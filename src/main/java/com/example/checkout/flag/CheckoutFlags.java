package com.example.checkout.flag;

import java.util.Map;

import org.jboss.logging.Logger;

import dev.openfeature.sdk.Client;
import dev.openfeature.sdk.EvaluationContext;
import dev.openfeature.sdk.ImmutableContext;
import dev.openfeature.sdk.Value;
import jakarta.enterprise.context.ApplicationScoped;

import com.example.checkout.model.Customer;

@ApplicationScoped
public class CheckoutFlags {

    private static final Logger LOG = Logger.getLogger(CheckoutFlags.class);

    private static final int NO_DISCOUNT = 0;

    private final Client client;

    public CheckoutFlags(final Client client) {
        this.client = client;
    }

    public boolean isFreeShipping() {
        return client.getBooleanValue("free-shipping", false);
    }

    public int discountPercent(final Customer customer) {
        final int percent = client.getIntegerValue("discount-percent", NO_DISCOUNT, toContext(customer));
        return requireValidPercent(percent);
    }

    public String checkoutFlow(final Customer customer) {
        return client.getStringValue("checkout-flow", "classic", toContext(customer));
    }

    // Flag values are edited outside the code, so treat them like any other input.
    private int requireValidPercent(final int percent) {
        if (percent < 0 || percent > 100) {
            LOG.warnf("Ignoring discount-percent=%d, expected 0 to 100", percent);
            return NO_DISCOUNT;
        }
        return percent;
    }

    private EvaluationContext toContext(final Customer customer) {
        return new ImmutableContext(customer.id(), Map.of("plan", new Value(customer.plan())));
    }
}
