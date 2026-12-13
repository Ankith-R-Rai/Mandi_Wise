package com.mandiwise.recommendation.controller;

import com.mandiwise.dashboard.service.FarmerActivityLogService;
import com.mandiwise.recommendation.dto.DistrictDto;
import com.mandiwise.recommendation.dto.RecommendationRequest;
import com.mandiwise.recommendation.dto.RecommendationResponse;
import com.mandiwise.recommendation.dto.VehicleDto;
import com.mandiwise.recommendation.service.RecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final FarmerActivityLogService activityLogService;

    public RecommendationController(
            RecommendationService recommendationService,
            FarmerActivityLogService activityLogService) {
        this.recommendationService = recommendationService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/districts")
    public ResponseEntity<List<DistrictDto>> getSupportedDistricts() {
        return ResponseEntity.ok(recommendationService.getSupportedDistricts());
    }

    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleDto>> getSupportedVehicles() {
        return ResponseEntity.ok(recommendationService.getSupportedVehicles());
    }

    @PostMapping("/compare")
    public ResponseEntity<RecommendationResponse> compareAndRecommend(
            @Valid @RequestBody RecommendationRequest request
    ) {
        RecommendationResponse response = recommendationService.compareAndRecommend(request);
        if (!request.isSkipHistoryLog()) {
            activityLogService.recordRecommendationForCurrentUser(request, response);
        }
        return ResponseEntity.ok(response);
    }
}
