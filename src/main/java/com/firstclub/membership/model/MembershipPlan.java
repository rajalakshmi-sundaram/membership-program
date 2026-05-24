package com.firstclub.membership.model;

import com.firstclub.membership.enums.PlanType;

/**
 * Represents a billing plan (Monthly / Quarterly / Yearly).
 * Duration in days is used to compute subscription expiry.
 */
public class MembershipPlan {

    private final String id;
    private final PlanType planType;
    private final double price;
    private final int durationDays;
    private final String description;

    public MembershipPlan(String id, PlanType planType, double price, int durationDays, String description) {
        this.id = id;
        this.planType = planType;
        this.price = price;
        this.durationDays = durationDays;
        this.description = description;
    }

    public String getId() { return id; }
    public PlanType getPlanType() { return planType; }
    public double getPrice() { return price; }
    public int getDurationDays() { return durationDays; }
    public String getDescription() { return description; }
}
