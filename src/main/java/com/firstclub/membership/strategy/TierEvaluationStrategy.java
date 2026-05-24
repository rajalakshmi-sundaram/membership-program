package com.firstclub.membership.strategy;

import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.UserOrder;

import java.util.List;

/**
 * Strategy interface for determining a user's eligible tier.
 *
 * New criteria (e.g., referral count, loyalty points) can be added
 * by implementing this interface without touching existing code.
 */
public interface TierEvaluationStrategy {

    /**
     * Evaluate the highest tier a user qualifies for based on their orders.
     *
     * @param userId  the user being evaluated
     * @param orders  full order history for this user
     * @return the highest TierLevel the user qualifies for, or SILVER as default
     */
    TierLevel evaluate(String userId, List<UserOrder> orders);

    /**
     * Human-readable name for logging/debugging.
     */
    String strategyName();
}
