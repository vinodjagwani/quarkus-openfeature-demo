package com.example.checkout.flag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

import com.example.checkout.model.Customer;

@QuarkusTest
class CheckoutFlagsTest {

    @Inject
    CheckoutFlags flags;

    @Test
    @DisplayName("Rollout gives the new flow to about 20% of customers")
    void testRolloutShare() {
        final long onePageCount = checkoutFlowsOf(1_000).stream().filter("one-page"::equals).count();

        assertTrue(onePageCount >= 150 && onePageCount <= 250, () -> "one-page count: " + onePageCount);
    }

    @Test
    @DisplayName("Rollout is sticky: the same customer always gets the same flow")
    void testRolloutIsSticky() {
        assertEquals(checkoutFlowsOf(100), checkoutFlowsOf(100));
    }

    private List<String> checkoutFlowsOf(final int customerCount) {
        return IntStream.range(0, customerCount)
                .mapToObj(this::aCustomer)
                .map(flags::checkoutFlow)
                .toList();
    }

    private Customer aCustomer(final int number) {
        return new Customer("customer-" + number, "standard");
    }
}
