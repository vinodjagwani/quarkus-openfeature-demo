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

    private final CheckoutService checkoutService;

    public CheckoutResource(final CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GET
    @Path("/{customerId}")
    public Quote quote(@PathParam("customerId") final String customerId,
            @QueryParam("plan") @DefaultValue("standard") final String plan,
            @QueryParam("subtotal") final @Nullable BigDecimal subtotal) {
        requirePositive(subtotal);
        return checkoutService.quote(new Customer(customerId, plan), subtotal);
    }

    private void requirePositive(final @Nullable BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() <= 0) {
            throw new BadRequestException("subtotal must be greater than zero");
        }
    }
}
