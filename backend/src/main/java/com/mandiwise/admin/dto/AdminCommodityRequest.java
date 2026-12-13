package com.mandiwise.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminCommodityRequest {

    @NotBlank(message = "Commodity name is required")
    @Size(max = 120, message = "Commodity name must not exceed 120 characters")
    private String name;

    @Size(max = 120, message = "Kannada name must not exceed 120 characters")
    private String kannadaName;

    @Size(max = 80, message = "Category must not exceed 80 characters")
    private String category;

    @Size(max = 32, message = "Standard unit must not exceed 32 characters")
    private String standardUnit = "QUINTAL";

    public AdminCommodityRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKannadaName() { return kannadaName; }
    public void setKannadaName(String kannadaName) { this.kannadaName = kannadaName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStandardUnit() { return standardUnit; }
    public void setStandardUnit(String standardUnit) { this.standardUnit = standardUnit; }
}
