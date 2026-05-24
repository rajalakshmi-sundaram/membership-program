package com.firstclub.membership.strategy;

import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.UserOrder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Assigns tier based on total lifetime order count.
 *   < 5  orders  → SILVER
 *   >= 5 orders  → GOLD
 *   >= 15 orders → PLATINUM
 *
 * Thresholds are intentionally kept as named constants for easy reconfiguration.
 */
@Component
public class OrderCountTierStrategy implements TierEvaluationStrategy {

    private static final int GOLD_THRESHOLD = 5;
    private static final int PLATINUM_THRESHOLD = 15;

    @Override
    public TierLevel evaluate(String userId, List<UserOrder> orders) {
        int count = orders.size();
        if (count >= PLATINUM_THRESHOLD) return TierLevel.PLATINUM;
        if (count >= GOLD_THRESHOLD)     return TierLevel.GOLD;
        return TierLevel.SILVER;
    }

    @Override
    public String strategyName() { return "ORDER_COUNT"; }
}
