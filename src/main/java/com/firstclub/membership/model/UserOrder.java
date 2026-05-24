package com.firstclub.membership.model;

import java.time.Instant;

/**
 * Represents a placed order. Used by tier evaluation strategies
 * to determine if a user qualifies for a tier upgrade.
 */
public class UserOrder {

    private final String orderId;
    private final String userId;
    private final double orderValue;
    private final Instant placedAt;
    private final String cohort;   // e.g. "PREMIUM_COHORT", "STUDENT", etc.

    public UserOrder(String orderId, String userId, double orderValue,
                     Instant placedAt, String cohort) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderValue = orderValue;
        this.placedAt = placedAt;
        this.cohort = cohort;
    }

    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public double getOrderValue() { return orderValue; }
    public Instant getPlacedAt() { return placedAt; }
    public String getCohort() { return cohort; }
}
