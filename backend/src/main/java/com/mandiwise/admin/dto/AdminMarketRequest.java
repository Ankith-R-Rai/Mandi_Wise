package com.mandiwise.admin.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class AdminMarketRequest {

    @NotBlank(message = "Market name is required")
    private String name;

    @NotBlank(message = "District is required")
    private String district;

    private String state = "Karnataka";
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String address;

    public AdminMarketRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
