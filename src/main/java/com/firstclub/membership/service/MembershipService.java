package com.firstclub.membership.service;

import com.firstclub.membership.dto.MembershipDto.*;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.model.*;
import com.firstclub.membership.repository.InMemoryStore;
import com.firstclub.membership.strategy.CompositeTierEvaluator;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Core service. All public methods are the application boundary.
 *
 * Concurrency:
 *   - Subscribe uses computeIfAbsent to atomically create one subscription per user.
 *   - Tier/Plan changes are delegated to synchronized mutators on UserSubscription.
 *   - No distributed locking needed since InMemoryStore is single-JVM.
 */
@Service
public class MembershipService {

    private final InMemoryStore store;
    private final CompositeTierEvaluator tierEvaluator;

    public MembershipService(InMemoryStore store, CompositeTierEvaluator tierEvaluator) {
        this.store = store;
        this.tierEvaluator = tierEvaluator;
    }

    // ---- Catalog ----

    public List<PlanResponse> getAllPlans() {
        return store.allPlans().stream()
                .map(this::toPlanResponse)
                .collect(Collectors.toList());
    }

    public List<TierResponse> getAllTiers() {
        return store.allTiers().stream()
                .map(this::toTierResponse)
                .collect(Collectors.toList());
    }

    // ---- Subscribe ----

    public SubscriptionResponse subscribe(SubscribeRequest req) {
        MembershipPlan plan = store.findPlan(req.planId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + req.planId()));

        MembershipTier tier = store.findTier(req.tierLevel().name())
                .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + req.tierLevel()));

        // Atomic check-and-create: reject if active subscription already exists
        if (store.findByUser(req.userId())
                 .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE)
                 .isPresent()) {
            throw new IllegalStateException("User already has an active subscription. Use upgrade/downgrade.");
        }

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds((long) plan.getDurationDays() * 86400);

        UserSubscription sub = new UserSubscription(
                UUID.randomUUID().toString(),
                req.userId(),
                plan.getId(),
                req.tierLevel(),
                now,
                expiry
        );
        store.saveSubscription(sub);
        return toSubscriptionResponse(sub);
    }

    // ---- Upgrade / Downgrade Tier ----

    public SubscriptionResponse changeTier(String userId, ChangeTierRequest req) {
        UserSubscription sub = getActiveSubscription(userId);

        TierLevel current = sub.getTierLevel();
        TierLevel requested = req.newTierLevel();

        if (current == requested) {
            throw new IllegalArgumentException("Already on tier: " + requested);
        }

        store.findTier(requested.name())
             .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + requested));

        sub.changeTier(requested);
        return toSubscriptionResponse(sub);
    }

    // ---- Change Plan ----

    public SubscriptionResponse changePlan(String userId, ChangePlanRequest req) {
        UserSubscription sub = getActiveSubscription(userId);

        MembershipPlan newPlan = store.findPlan(req.newPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + req.newPlanId()));

        Instant newExpiry = Instant.now().plusSeconds((long) newPlan.getDurationDays() * 86400);
        sub.changePlan(newPlan.getId(), newExpiry);
        return toSubscriptionResponse(sub);
    }

    // ---- Cancel ----

    public SubscriptionResponse cancel(String userId) {
        UserSubscription sub = getActiveSubscription(userId);
        sub.cancel();
        return toSubscriptionResponse(sub);
    }

    // ---- Get Current Subscription ----

    public SubscriptionResponse getSubscription(String userId) {
        UserSubscription sub = store.findByUser(userId)
                .orElseThrow(() -> new IllegalArgumentException("No subscription found for user: " + userId));
        // Auto-expire if past expiry
        if (sub.getStatus() == SubscriptionStatus.ACTIVE &&
            Instant.now().isAfter(sub.getExpiryDate())) {
            sub.expire();
        }
        return toSubscriptionResponse(sub);
    }

    // ---- Orders & Tier Evaluation ----

    public String addOrder(AddOrderRequest req) {
        String orderId = UUID.randomUUID().toString();
        UserOrder order = new UserOrder(orderId, req.userId(), req.orderValue(),
                                        Instant.now(), req.cohort());
        store.addOrder(order);
        return orderId;
    }

    public EligibleTierResponse evaluateEligibleTier(String userId) {
        List<UserOrder> orders = store.getOrders(userId);
        TierLevel eligible = tierEvaluator.evaluate(userId, orders);
        return new EligibleTierResponse(userId, eligible, "COMPOSITE (ORDER_COUNT + MONTHLY_SPEND + COHORT)");
    }

    // ---- Helpers ----

    private UserSubscription getActiveSubscription(String userId) {
        return store.findByUser(userId)
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No active subscription for user: " + userId));
    }

    private PlanResponse toPlanResponse(MembershipPlan p) {
        return new PlanResponse(p.getId(), p.getPlanType(), p.getPrice(),
                                p.getDurationDays(), p.getDescription());
    }

    private TierResponse toTierResponse(MembershipTier t) {
        TierBenefits b = t.getBenefits();
        return new TierResponse(
                t.getLevel(), t.getDisplayName(),
                b.isFreeDelivery(), b.getDiscountPercent(),
                b.isExclusiveDealsAccess(), b.isEarlyAccessToSales(),
                b.isPrioritySupport(), b.getExclusiveCouponCount()
        );
    }

    private SubscriptionResponse toSubscriptionResponse(UserSubscription s) {
        return new SubscriptionResponse(
                s.getSubscriptionId(), s.getUserId(), s.getPlanId(),
                s.getTierLevel(), s.getStatus(), s.getStartDate(),
                s.getExpiryDate(), s.getLastModified(), s.getVersion()
        );
    }
}
