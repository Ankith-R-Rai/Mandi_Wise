package com.mandiwise.buyer.controller;

import com.mandiwise.buyer.dto.*;
import com.mandiwise.buyer.service.BuyerService;
import com.mandiwise.common.dto.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/buyers")
public class BuyerController {

    private final BuyerService buyerService;

    public BuyerController(BuyerService buyerService) {
        this.buyerService = buyerService;
    }

    /**
     * Discovers highway corridor buyers along the route between origin and destination.
     */
    @GetMapping("/route")
    public ResponseEntity<ApiResponse<RouteBuyerResponseDto>> getRouteBuyers(
            @RequestParam(required = false, defaultValue = "Kolar") String originDistrict,
            @RequestParam(required = false, defaultValue = "Bengaluru Urban") String destinationDistrict,
            @RequestParam(required = false) String commodityName,
            @RequestParam(required = false, defaultValue = "1000.0") Double quantityKg,
            @RequestParam(required = false) String cropGrade) {

        RouteBuyerResponseDto response = buyerService.getRouteBuyers(
                originDistrict, destinationDistrict, commodityName, quantityKg, cropGrade
        );
        return ResponseEntity.ok(ApiResponse.success("Route buyers discovered successfully", response));
    }

    /**
     * Standalone browsing query for all verified/unverified commercial buyers with filters.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BuyerDto>>> getAllBuyers(
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String buyerType,
            @RequestParam(required = false) String highwayCorridor,
            @RequestParam(required = false, defaultValue = "false") boolean verifiedOnly,
            @RequestParam(required = false) String commodityName,
            @RequestParam(required = false) String searchQuery,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false, defaultValue = "name") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<BuyerDto> buyers = buyerService.getAllBuyers(
                district, buyerType, highwayCorridor, verifiedOnly, commodityName, searchQuery, pageRequest
        );
        return ResponseEntity.ok(ApiResponse.success("Buyers retrieved successfully", buyers));
    }

    /**
     * Detailed profile of a specific buyer.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuyerDto>> getBuyerById(@PathVariable UUID id) {
        BuyerDto buyer = buyerService.getBuyerById(id);
        return ResponseEntity.ok(ApiResponse.success("Buyer details retrieved successfully", buyer));
    }

    /**
     * Financial deal audit comparing APMC Mandi Auction vs En-Route Direct Deal.
     */
    @PostMapping("/audit-deal")
    public ResponseEntity<ApiResponse<DealAuditResponseDto>> calculateDealAudit(
            @RequestBody DealAuditRequestDto request) {

        DealAuditResponseDto audit = buyerService.calculateDealAudit(request);
        return ResponseEntity.ok(ApiResponse.success("Deal audit calculated successfully", audit));
    }

    /**
     * Distinct filter metadata for corridor discovery and district explorer.
     */
    @GetMapping("/filters")
    public ResponseEntity<ApiResponse<BuyerFilterOptionsDto>> getFilterOptions() {
        BuyerFilterOptionsDto filters = buyerService.getFilterOptions();
        return ResponseEntity.ok(ApiResponse.success("Filter options retrieved successfully", filters));
    }
}
