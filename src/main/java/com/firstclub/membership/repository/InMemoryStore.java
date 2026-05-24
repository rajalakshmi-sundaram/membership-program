package com.firstclub.membership.repository;

import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.UserOrder;
import com.firstclub.membership.model.UserSubscription;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe in-memory store. ConcurrentHashMap for O(1) lookups.
 * CopyOnWriteArrayList for order history (read-heavy, infrequent writes).
 */
@Repository
public class InMemoryStore {

    // Plans and tiers are immutable after boot — plain maps are fine
    private final Map<String, MembershipPlan> plans = new ConcurrentHashMap<>();
    private final Map<String, MembershipTier> tiers = new ConcurrentHashMap<>();

    // Subscriptions — one active subscription per user
    private final Map<String, UserSubscription> subscriptionsByUser = new ConcurrentHashMap<>();
    private final Map<String, UserSubscription> subscriptionsById   = new ConcurrentHashMap<>();

    // Orders per user
    private final Map<String, List<UserOrder>> ordersByUser = new ConcurrentHashMap<>();

    // ---- Plans ----
    public void savePlan(MembershipPlan plan) { plans.put(plan.getId(), plan); }
    public Optional<MembershipPlan> findPlan(String planId) { return Optional.ofNullable(plans.get(planId)); }
    public Collection<MembershipPlan> allPlans() { return Collections.unmodifiableCollection(plans.values()); }

    // ---- Tiers ----
    public void saveTier(MembershipTier tier) { tiers.put(tier.getLevel().name(), tier); }
    public Optional<MembershipTier> findTier(String levelName) { return Optional.ofNullable(tiers.get(levelName)); }
    public Collection<MembershipTier> allTiers() { return Collections.unmodifiableCollection(tiers.values()); }

    // ---- Subscriptions ----
    public void saveSubscription(UserSubscription sub) {
        subscriptionsByUser.put(sub.getUserId(), sub);
        subscriptionsById.put(sub.getSubscriptionId(), sub);
    }

    public Optional<UserSubscription> findByUser(String userId) {
        return Optional.ofNullable(subscriptionsByUser.get(userId));
    }

    public Optional<UserSubscription> findById(String subscriptionId) {
        return Optional.ofNullable(subscriptionsById.get(subscriptionId));
    }

    public void removeSubscription(String userId) {
        UserSubscription sub = subscriptionsByUser.remove(userId);
        if (sub != null) subscriptionsById.remove(sub.getSubscriptionId());
    }

    // ---- Orders ----
    public void addOrder(UserOrder order) {
        ordersByUser
            .computeIfAbsent(order.getUserId(), k -> new CopyOnWriteArrayList<>())
            .add(order);
    }

    public List<UserOrder> getOrders(String userId) {
        return Collections.unmodifiableList(
            ordersByUser.getOrDefault(userId, Collections.emptyList())
        );
    }
}
