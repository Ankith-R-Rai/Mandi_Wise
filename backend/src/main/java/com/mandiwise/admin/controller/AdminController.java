package com.mandiwise.admin.controller;

import com.mandiwise.admin.dto.AdminCommodityRequest;
import com.mandiwise.admin.dto.AdminMarketRequest;
import com.mandiwise.admin.dto.AdminOverviewResponseDto;
import com.mandiwise.admin.service.AdminService;
import com.mandiwise.common.dto.ApiResponse;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.Market;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<AdminOverviewResponseDto>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success("Admin overview loaded", adminService.getOverview()));
    }

    @PostMapping("/ingestion/sync")
    public ResponseEntity<ApiResponse<Map<String, Object>>> triggerCanonicalSync(
            @AuthenticationPrincipal UserDetails userDetails) {
        int processed = adminService.triggerCanonicalSync(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(
                "Canonical market data synchronized",
                Map.of("recordsProcessed", processed)));
    }

    @GetMapping("/markets")
    public ResponseEntity<ApiResponse<List<Market>>> getMarkets() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllMarkets()));
    }

    @PostMapping("/markets")
    public ResponseEntity<ApiResponse<Market>> createMarket(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AdminMarketRequest request) {
        Market created = adminService.createMarket(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Market created", created));
    }

    @PatchMapping("/markets/{id}/status")
    public ResponseEntity<ApiResponse<Market>> toggleMarketStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        Market updated = adminService.toggleMarketStatus(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Market status updated", updated));
    }

    @GetMapping("/commodities")
    public ResponseEntity<ApiResponse<List<Commodity>>> getCommodities() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllCommodities()));
    }

    @PostMapping("/commodities")
    public ResponseEntity<ApiResponse<Commodity>> createCommodity(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AdminCommodityRequest request) {
        Commodity created = adminService.createCommodity(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Commodity created", created));
    }

    @PatchMapping("/commodities/{id}/status")
    public ResponseEntity<ApiResponse<Commodity>> toggleCommodityStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        Commodity updated = adminService.toggleCommodityStatus(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Commodity status updated", updated));
    }
}
