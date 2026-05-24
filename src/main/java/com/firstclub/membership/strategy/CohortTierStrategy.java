package com.firstclub.membership.strategy;

import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.UserOrder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Assigns tier based on the cohort tag attached to the user's orders.
 * If ANY order carries a qualifying cohort tag, the user is elevated.
 *
 * Cohort → Tier mapping is fully configurable via the sets below.
 */
@Component
public class CohortTierStrategy implements TierEvaluationStrategy {

    private static final Set<String> PLATINUM_COHORTS = Set.of("PREMIUM_COHORT", "VIP");
    private static final Set<String> GOLD_COHORTS     = Set.of("LOYALTY_COHORT", "STUDENT");

    @Override
    public TierLevel evaluate(String userId, List<UserOrder> orders) {
        boolean hasPlatinumCohort = orders.stream()
                .anyMatch(o -> o.getCohort() != null && PLATINUM_COHORTS.contains(o.getCohort()));
        if (hasPlatinumCohort) return TierLevel.PLATINUM;

        boolean hasGoldCohort = orders.stream()
                .anyMatch(o -> o.getCohort() != null && GOLD_COHORTS.contains(o.getCohort()));
        if (hasGoldCohort) return TierLevel.GOLD;

        return TierLevel.SILVER;
    }

    @Override
    public String strategyName() { return "COHORT"; }
}
