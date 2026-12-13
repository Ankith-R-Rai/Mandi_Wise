package com.mandiwise.dashboard.controller;

import com.mandiwise.common.dto.ApiResponse;
import com.mandiwise.dashboard.dto.FarmerDashboardResponseDto;
import com.mandiwise.dashboard.service.FarmerDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@PreAuthorize("hasRole('FARMER') or hasRole('ADMIN')")
public class FarmerDashboardController {

    private final FarmerDashboardService dashboardService;

    public FarmerDashboardController(FarmerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<FarmerDashboardResponseDto>> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        FarmerDashboardResponseDto response = dashboardService.getDashboard(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Farmer dashboard loaded successfully", response));
    }
}
