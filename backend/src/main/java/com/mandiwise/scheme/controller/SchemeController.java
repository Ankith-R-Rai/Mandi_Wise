package com.mandiwise.scheme.controller;

import com.mandiwise.common.dto.ApiResponse;
import com.mandiwise.scheme.dto.*;
import com.mandiwise.scheme.service.SchemeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/schemes")
public class SchemeController {

    private final SchemeService schemeService;

    public SchemeController(SchemeService schemeService) {
        this.schemeService = schemeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SchemeDto>>> getSchemes(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "true") boolean includeOutdated,
            @RequestParam(required = false, defaultValue = "false") boolean potentiallyEligibleOnly,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal landAreaAcres,
            @RequestParam(required = false) String farmerCategory,
            @RequestParam(required = false) String irrigationType,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String crop) {

        SchemeContextParams ctx = new SchemeContextParams(district, landAreaAcres, farmerCategory, irrigationType, season, crop);
        List<SchemeDto> schemes = schemeService.getSchemes(level, category, status, search, includeOutdated, potentiallyEligibleOnly, ctx);
        return ResponseEntity.ok(ApiResponse.success("Government schemes evaluated successfully", schemes));
    }

    @GetMapping("/filters")
    public ResponseEntity<ApiResponse<SchemeFilterOptionsDto>> getFilterOptions() {
        return ResponseEntity.ok(ApiResponse.success("Scheme filter options retrieved successfully", schemeService.getFilterOptions()));
    }

    @GetMapping("/profile-context")
    public ResponseEntity<ApiResponse<FarmerContextSnapshotDto>> getProfileContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
                ? auth.getName()
                : null;
        return ResponseEntity.ok(ApiResponse.success("Farmer profile context resolved", schemeService.getProfileContext(email)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SchemeDetailDto>> getSchemeById(
            @PathVariable UUID id,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal landAreaAcres,
            @RequestParam(required = false) String farmerCategory,
            @RequestParam(required = false) String irrigationType,
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String crop) {

        SchemeContextParams ctx = new SchemeContextParams(district, landAreaAcres, farmerCategory, irrigationType, season, crop);
        SchemeDetailDto detail = schemeService.getSchemeById(id, ctx);
        return ResponseEntity.ok(ApiResponse.success("Scheme details retrieved successfully", detail));
    }
}
