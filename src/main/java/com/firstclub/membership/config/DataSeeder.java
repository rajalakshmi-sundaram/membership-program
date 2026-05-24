package com.firstclub.membership.config;

import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.TierBenefits;
import com.firstclub.membership.repository.InMemoryStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds reference data on startup.
 * To change plan pricing or tier benefits, edit this class only.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final InMemoryStore store;

    public DataSeeder(InMemoryStore store) { this.store = store; }

    @Override
    public void run(String... args) {
        seedPlans();
        seedTiers();
    }

    private void seedPlans() {
        store.savePlan(new MembershipPlan("PLAN_MONTHLY",   PlanType.MONTHLY,   199.0,  30,  "Monthly Plan - ₹199/month"));
        store.savePlan(new MembershipPlan("PLAN_QUARTERLY", PlanType.QUARTERLY, 499.0,  90,  "Quarterly Plan - ₹499/quarter (save 16%)"));
        store.savePlan(new MembershipPlan("PLAN_YEARLY",    PlanType.YEARLY,    1499.0, 365, "Yearly Plan - ₹1499/year (save 37%)"));
    }

    private void seedTiers() {
        store.saveTier(new MembershipTier(TierLevel.SILVER, "Silver",
            TierBenefits.builder()
                .freeDelivery(false)
                .discountPercent(5.0)
                .exclusiveDealsAccess(false)
                .earlyAccessToSales(false)
                .prioritySupport(false)
                .exclusiveCouponCount(1)
                .build()));

        store.saveTier(new MembershipTier(TierLevel.GOLD, "Gold",
            TierBenefits.builder()
                .freeDelivery(true)
                .discountPercent(10.0)
                .exclusiveDealsAccess(true)
                .earlyAccessToSales(false)
                .prioritySupport(false)
                .exclusiveCouponCount(3)
                .build()));

        store.saveTier(new MembershipTier(TierLevel.PLATINUM, "Platinum",
            TierBenefits.builder()
                .freeDelivery(true)
                .discountPercent(15.0)
                .exclusiveDealsAccess(true)
                .earlyAccessToSales(true)
                .prioritySupport(true)
                .exclusiveCouponCount(5)
                .build()));
    }
}
