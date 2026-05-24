package com.firstclub.membership.model;

/**
 * Configurable benefits per tier. Designed as a value object.
 * New benefit types can be added here without changing any other layer.
 */
public class TierBenefits {

    private final boolean freeDelivery;
    private final double discountPercent;       // extra % discount on selected items
    private final boolean exclusiveDealsAccess;
    private final boolean earlyAccessToSales;
    private final boolean prioritySupport;
    private final int exclusiveCouponCount;     // coupons issued per billing cycle

    private TierBenefits(Builder b) {
        this.freeDelivery = b.freeDelivery;
        this.discountPercent = b.discountPercent;
        this.exclusiveDealsAccess = b.exclusiveDealsAccess;
        this.earlyAccessToSales = b.earlyAccessToSales;
        this.prioritySupport = b.prioritySupport;
        this.exclusiveCouponCount = b.exclusiveCouponCount;
    }

    public boolean isFreeDelivery() { return freeDelivery; }
    public double getDiscountPercent() { return discountPercent; }
    public boolean isExclusiveDealsAccess() { return exclusiveDealsAccess; }
    public boolean isEarlyAccessToSales() { return earlyAccessToSales; }
    public boolean isPrioritySupport() { return prioritySupport; }
    public int getExclusiveCouponCount() { return exclusiveCouponCount; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean freeDelivery;
        private double discountPercent;
        private boolean exclusiveDealsAccess;
        private boolean earlyAccessToSales;
        private boolean prioritySupport;
        private int exclusiveCouponCount;

        public Builder freeDelivery(boolean v) { this.freeDelivery = v; return this; }
        public Builder discountPercent(double v) { this.discountPercent = v; return this; }
        public Builder exclusiveDealsAccess(boolean v) { this.exclusiveDealsAccess = v; return this; }
        public Builder earlyAccessToSales(boolean v) { this.earlyAccessToSales = v; return this; }
        public Builder prioritySupport(boolean v) { this.prioritySupport = v; return this; }
        public Builder exclusiveCouponCount(int v) { this.exclusiveCouponCount = v; return this; }
        public TierBenefits build() { return new TierBenefits(this); }
    }
}
