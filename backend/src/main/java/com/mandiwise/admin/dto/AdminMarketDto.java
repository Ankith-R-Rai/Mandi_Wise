package com.mandiwise.admin.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminMarketDto(
        UUID id,
        String name,
        String normalizedName,
        String district,
        String state,
        BigDecimal latitude,
        BigDecimal longitude,
        String address,
        boolean active
) {}
