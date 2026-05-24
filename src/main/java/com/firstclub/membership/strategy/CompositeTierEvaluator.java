package com.firstclub.membership.strategy;

import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.UserOrder;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Composite evaluator: runs all registered strategies and awards
 * the user the highest tier they qualify for across any strategy.
 *
 * Open/Closed: adding a new strategy is just adding a new Spring bean
 * that implements TierEvaluationStrategy — no changes here needed.
 */
@Component
public class CompositeTierEvaluator {

    private final List<TierEvaluationStrategy> strategies;

    public CompositeTierEvaluator(List<TierEvaluationStrategy> strategies) {
        this.strategies = strategies;
    }

    public TierLevel evaluate(String userId, List<UserOrder> orders) {
        return strategies.stream()
                .map(s -> s.evaluate(userId, orders))
                .max(Comparator.comparingInt(TierLevel::getRank))
                .orElse(TierLevel.SILVER);
    }
}
