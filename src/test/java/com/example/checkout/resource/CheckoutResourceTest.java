package com.example.checkout.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.openfeature.sdk.FlagValueType;
import io.quarkiverse.openfeature.junit.TestFlag;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.ValidatableResponse;

@QuarkusTest
class CheckoutResourceTest {

    private static final String STANDARD_PLAN = "standard";
    private static final String GOLD_PLAN = "gold";
    private static final String SUBTOTAL = "100.00";
    private static final String DISCOUNT = "discount";
    private static final String SHIPPING = "shipping";
    private static final String TOTAL = "total";

    @Test
    @DisplayName("Standard customer pays full price plus shipping")
    void testStandardPlan() {
        requestQuote(STANDARD_PLAN, SUBTOTAL)
                .statusCode(200)
                .body(DISCOUNT, is(0.0f))
                .body(SHIPPING, is(5.0f))
                .body(TOTAL, is(105.0f))
                .body("currency", is("USD"));
    }

    @Test
    @DisplayName("Gold customer gets 10% off from the targeting rule in flags.json")
    void testGoldPlan() {
        requestQuote(GOLD_PLAN, SUBTOTAL)
                .statusCode(200)
                .body(DISCOUNT, is(10.0f))
                .body(TOTAL, is(95.0f));
    }

    @Test
    @DisplayName("Discount is rounded half up to two decimals")
    void testDiscountRounding() {
        requestQuote(GOLD_PLAN, "9.99")
                .statusCode(200)
                .body(DISCOUNT, is(1.0f))
                .body(TOTAL, is(13.99f));
    }

    @Test
    @TestFlag(key = "free-shipping", value = "true")
    @DisplayName("Free shipping switch removes the shipping cost")
    void testFreeShipping() {
        requestQuote(STANDARD_PLAN, SUBTOTAL)
                .statusCode(200)
                .body(SHIPPING, is(0.0f))
                .body(TOTAL, is(100.0f));
    }

    @Test
    @TestFlag(key = "checkout-flow", value = "one-page", type = FlagValueType.STRING)
    @DisplayName("Forced variant is returned whatever the rollout rule says")
    void testForcedCheckoutFlow() {
        requestQuote(STANDARD_PLAN, SUBTOTAL)
                .statusCode(200)
                .body("checkoutFlow", is("one-page"));
    }

    @Test
    @TestFlag(key = "discount-percent", value = "150", type = FlagValueType.INTEGER)
    @DisplayName("Out-of-range discount from a flag is ignored")
    void testInvalidDiscount() {
        requestQuote(GOLD_PLAN, SUBTOTAL)
                .statusCode(200)
                .body(DISCOUNT, is(0.0f))
                .body(TOTAL, is(105.0f));
    }

    @Test
    @DisplayName("Zero subtotal is rejected")
    void testZeroSubtotal() {
        requestQuote(STANDARD_PLAN, "0").statusCode(400);
    }

    @Test
    @DisplayName("Subtotal below one cent is rejected instead of rounding to zero")
    void testSubtotalBelowMinimum() {
        requestQuote(STANDARD_PLAN, "0.001").statusCode(400);
    }

    @Test
    @DisplayName("Subtotal above the maximum is rejected")
    void testSubtotalAboveMaximum() {
        requestQuote(STANDARD_PLAN, "1000000.01").statusCode(400);
    }

    @Test
    @DisplayName("Subtotal with a huge exponent is rejected")
    void testSubtotalHugeExponent() {
        requestQuote(STANDARD_PLAN, "1e100000").statusCode(400);
    }

    @Test
    @DisplayName("Smallest and largest allowed subtotals are accepted")
    void testSubtotalLimits() {
        requestQuote(STANDARD_PLAN, "0.01").statusCode(200);
        requestQuote(STANDARD_PLAN, "1000000").statusCode(200);
    }

    @Test
    @DisplayName("Missing subtotal is rejected")
    void testMissingSubtotal() {
        given().when().get("/checkout/alice").then().statusCode(400);
    }

    private ValidatableResponse requestQuote(final String plan, final String subtotal) {
        return given()
                .queryParam("plan", plan)
                .queryParam("subtotal", subtotal)
                .when().get("/checkout/alice")
                .then();
    }
}
