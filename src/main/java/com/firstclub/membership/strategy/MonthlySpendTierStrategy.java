package com.firstclub.membership.strategy;

import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.UserOrder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Assigns tier based on total spend in the current calendar month.
 *   < ₹2,000  → SILVER
 *   >= ₹2,000 → GOLD
 *   >= ₹5,000 → PLATINUM
 */
@Component
public class MonthlySpendTierStrategy implements TierEvaluationStrategy {

    private static final double GOLD_THRESHOLD      = 2000.0;
    private static final double PLATINUM_THRESHOLD  = 5000.0;

    @Override
    public TierLevel evaluate(String userId, List<UserOrder> orders) {
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);

        double monthlySpend = orders.stream()
                .filter(o -> o.getPlacedAt().isAfter(thirtyDaysAgo))
                .mapToDouble(UserOrder::getOrderValue)
                .sum();

        if (monthlySpend >= PLATINUM_THRESHOLD) return TierLevel.PLATINUM;
        if (monthlySpend >= GOLD_THRESHOLD)     return TierLevel.GOLD;
        return TierLevel.SILVER;
    }

    @Override
    public String strategyName() { return "MONTHLY_SPEND"; }
}
