package com.firstclub.membership.model;

import com.firstclub.membership.enums.TierLevel;

/**
 * Represents a membership tier with its associated benefits.
 * Benefits are fully configurable via TierBenefits.
 */
public class MembershipTier {

    private final TierLevel level;
    private final String displayName;
    private final TierBenefits benefits;

    public MembershipTier(TierLevel level, String displayName, TierBenefits benefits) {
        this.level = level;
        this.displayName = displayName;
        this.benefits = benefits;
    }

    public TierLevel getLevel() { return level; }
    public String getDisplayName() { return displayName; }
    public TierBenefits getBenefits() { return benefits; }
}
