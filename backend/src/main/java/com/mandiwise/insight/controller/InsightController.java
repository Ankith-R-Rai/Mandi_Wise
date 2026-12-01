package com.mandiwise.insight.controller;

import com.mandiwise.common.dto.ApiResponse;
import com.mandiwise.insight.dto.CropRotationResponseDto;
import com.mandiwise.insight.dto.InsightsOverviewResponseDto;
import com.mandiwise.insight.service.InsightService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/insights")
public class InsightController {

    private final InsightService insightService;

    public InsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<InsightsOverviewResponseDto>> getInsights(
            @RequestParam(required = false) String commodity,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String soilType,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String reliabilityTier,
            @RequestParam(required = false) String search) {

        InsightsOverviewResponseDto response = insightService.getInsights(
                commodity, category, district, soilType, season, reliabilityTier, search);
        return ResponseEntity.ok(ApiResponse.success("Agricultural insights retrieved successfully", response));
    }

    @GetMapping("/crop-rotation")
    public ResponseEntity<ApiResponse<CropRotationResponseDto>> getCropRotation(
            @RequestParam(required = false, defaultValue = "Tomato") String previousCrop,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String soilType,
            @RequestParam(required = false) String irrigationType,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) BigDecimal landAreaAcres,
            @RequestParam(required = false, defaultValue = "COMPOSITE") String sortBy) {

        CropRotationResponseDto response = insightService.getCropRotationSuggestions(
                previousCrop, district, soilType, irrigationType, season, landAreaAcres, sortBy);
        return ResponseEntity.ok(ApiResponse.success("Crop rotation guidance retrieved successfully", response));
    }
}
