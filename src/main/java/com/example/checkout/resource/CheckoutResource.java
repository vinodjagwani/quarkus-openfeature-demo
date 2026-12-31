package com.example.checkout.resource;

import java.math.BigDecimal;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;

import org.jspecify.annotations.Nullable;

import com.example.checkout.service.CheckoutService;
import com.example.checkout.model.Customer;
import com.example.checkout.model.Quote;

@Path("/checkout")
public class CheckoutResource {

    private static final BigDecimal MIN_SUBTOTAL = new BigDecimal("0.01");
    private static final BigDecimal MAX_SUBTOTAL = new BigDecimal("1000000");

    private final CheckoutService checkoutService;

    public CheckoutResource(final CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GET
    @Path("/{customerId}")
    public Quote quote(@PathParam("customerId") final String customerId,
            @QueryParam("plan") @DefaultValue("standard") final String plan,
            @QueryParam("subtotal") final @Nullable BigDecimal subtotal) {
        requireValidSubtotal(subtotal);
        return checkoutService.quote(new Customer(customerId, plan), subtotal);
    }

    // The upper limit also stops short input such as 1e3000000 from expanding into millions of digits.
    private void requireValidSubtotal(final @Nullable BigDecimal subtotal) {
        if (subtotal == null || subtotal.compareTo(MIN_SUBTOTAL) < 0 || subtotal.compareTo(MAX_SUBTOTAL) > 0) {
            throw new BadRequestException("subtotal must be between 0.01 and 1000000");
        }
    }
}
