package com.mandiwise.admin.dto;

import jakarta.validation.constraints.NotBlank;

public class AdminCommodityRequest {

    @NotBlank(message = "Commodity name is required")
    private String name;

    private String kannadaName;
    private String category;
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
