package com.firstclub.membership.controller;

import com.firstclub.membership.dto.MembershipDto.*;
import com.firstclub.membership.service.MembershipService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MembershipController {

    private final MembershipService service;

    public MembershipController(MembershipService service) { this.service = service; }

    // -------- Catalog --------

    /** GET /api/v1/plans — list all available plans */
    @GetMapping("/plans")
    public ApiResponse<List<PlanResponse>> getPlans() {
        return ApiResponse.ok(service.getAllPlans());
    }

    /** GET /api/v1/tiers — list all tiers with benefits */
    @GetMapping("/tiers")
    public ApiResponse<List<TierResponse>> getTiers() {
        return ApiResponse.ok(service.getAllTiers());
    }

    // -------- Subscription lifecycle --------

    /** POST /api/v1/subscriptions — subscribe to a plan + tier */
    @PostMapping("/subscriptions")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Subscribed successfully", service.subscribe(req)));
    }

    /** GET /api/v1/subscriptions/{userId} — get current subscription */
    @GetMapping("/subscriptions/{userId}")
    public ApiResponse<SubscriptionResponse> getSubscription(@PathVariable String userId) {
        return ApiResponse.ok(service.getSubscription(userId));
    }

    /** PATCH /api/v1/subscriptions/{userId}/tier — upgrade or downgrade tier */
    @PatchMapping("/subscriptions/{userId}/tier")
    public ApiResponse<SubscriptionResponse> changeTier(
            @PathVariable String userId,
            @Valid @RequestBody ChangeTierRequest req) {
        return ApiResponse.ok("Tier updated", service.changeTier(userId, req));
    }

    /** PATCH /api/v1/subscriptions/{userId}/plan — change billing plan */
    @PatchMapping("/subscriptions/{userId}/plan")
    public ApiResponse<SubscriptionResponse> changePlan(
            @PathVariable String userId,
            @Valid @RequestBody ChangePlanRequest req) {
        return ApiResponse.ok("Plan updated", service.changePlan(userId, req));
    }

    /** DELETE /api/v1/subscriptions/{userId} — cancel subscription */
    @DeleteMapping("/subscriptions/{userId}")
    public ApiResponse<SubscriptionResponse> cancel(@PathVariable String userId) {
        return ApiResponse.ok("Subscription cancelled", service.cancel(userId));
    }

    // -------- Orders & Tier Evaluation --------

    /** POST /api/v1/orders — record an order (for tier evaluation) */
    @PostMapping("/orders")
    public ApiResponse<String> addOrder(@Valid @RequestBody AddOrderRequest req) {
        String orderId = service.addOrder(req);
        return ApiResponse.ok("Order recorded", orderId);
    }

    /** GET /api/v1/users/{userId}/eligible-tier — evaluate what tier user qualifies for */
    @GetMapping("/users/{userId}/eligible-tier")
    public ApiResponse<EligibleTierResponse> eligibleTier(@PathVariable String userId) {
        return ApiResponse.ok(service.evaluateEligibleTier(userId));
    }
}
