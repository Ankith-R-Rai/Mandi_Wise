package com.mandiwise.admin.dto;

import java.util.UUID;

public record AdminCommodityDto(
        UUID id,
        String name,
        String normalizedName,
        String kannadaName,
        String category,
        String standardUnit,
        boolean active
) {}
