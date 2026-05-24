package com.firstclub.membership.model;

import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Core aggregate representing a user's active membership.
 *
 * Concurrency: uses an AtomicInteger version for optimistic locking.
 * Writers must read the version, perform CAS, and retry on conflict.
 * All mutable fields are written inside synchronized blocks on 'this'
 * to ensure visibility without sacrificing read throughput.
 */
public class UserSubscription {

    private final String subscriptionId;
    private final String userId;

    // guarded by synchronized(this)
    private String planId;
    private TierLevel tierLevel;
    private SubscriptionStatus status;
    private Instant startDate;
    private Instant expiryDate;
    private Instant lastModified;

    // optimistic version counter
    private final AtomicInteger version = new AtomicInteger(0);

    public UserSubscription(String subscriptionId, String userId,
                            String planId, TierLevel tierLevel,
                            Instant startDate, Instant expiryDate) {
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.planId = planId;
        this.tierLevel = tierLevel;
        this.status = SubscriptionStatus.ACTIVE;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.lastModified = Instant.now();
    }

    // ---- Thread-safe mutators ----

    public synchronized void changeTier(TierLevel newTier) {
        this.tierLevel = newTier;
        this.lastModified = Instant.now();
        version.incrementAndGet();
    }

    public synchronized void changePlan(String newPlanId, Instant newExpiry) {
        this.planId = newPlanId;
        this.expiryDate = newExpiry;
        this.lastModified = Instant.now();
        version.incrementAndGet();
    }

    public synchronized void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
        this.lastModified = Instant.now();
        version.incrementAndGet();
    }

    public synchronized void expire() {
        this.status = SubscriptionStatus.EXPIRED;
        this.lastModified = Instant.now();
        version.incrementAndGet();
    }

    // ---- Reads (safe due to synchronized writes) ----

    public String getSubscriptionId() { return subscriptionId; }
    public String getUserId() { return userId; }
    public synchronized String getPlanId() { return planId; }
    public synchronized TierLevel getTierLevel() { return tierLevel; }
    public synchronized SubscriptionStatus getStatus() { return status; }
    public synchronized Instant getStartDate() { return startDate; }
    public synchronized Instant getExpiryDate() { return expiryDate; }
    public synchronized Instant getLastModified() { return lastModified; }
    public int getVersion() { return version.get(); }
}
