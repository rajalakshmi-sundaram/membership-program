package com.firstclub.membership.dto;

import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public class MembershipDto {

    // ---- Request DTOs ----

    public record SubscribeRequest(
        @NotBlank String userId,
        @NotBlank String planId,
        @NotNull  TierLevel tierLevel
    ) {}

    public record ChangeTierRequest(
        @NotNull TierLevel newTierLevel
    ) {}

    public record ChangePlanRequest(
        @NotBlank String newPlanId
    ) {}

    public record AddOrderRequest(
        @NotBlank  String userId,
        @Positive  double orderValue,
        String cohort    // optional
    ) {}

    // ---- Response DTOs ----

    public record PlanResponse(
        String id,
        PlanType planType,
        double price,
        int durationDays,
        String description
    ) {}

    public record TierResponse(
        TierLevel level,
        String displayName,
        boolean freeDelivery,
        double discountPercent,
        boolean exclusiveDealsAccess,
        boolean earlyAccessToSales,
        boolean prioritySupport,
        int exclusiveCouponCount
    ) {}

    public record SubscriptionResponse(
        String subscriptionId,
        String userId,
        String planId,
        TierLevel tierLevel,
        SubscriptionStatus status,
        Instant startDate,
        Instant expiryDate,
        Instant lastModified,
        int version
    ) {}

    public record EligibleTierResponse(
        String userId,
        TierLevel eligibleTier,
        String evaluatedBy
    ) {}

    public record ApiResponse<T>(boolean success, String message, T data) {
        public static <T> ApiResponse<T> ok(T data) {
            return new ApiResponse<>(true, "OK", data);
        }
        public static <T> ApiResponse<T> ok(String message, T data) {
            return new ApiResponse<>(true, message, data);
        }
        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, message, null);
        }
    }
}
