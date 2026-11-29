package com.mandiwise.buyer.dto;

import java.util.List;

public class BuyerFilterOptionsDto {

    private List<String> districts;
    private List<String> buyerTypes;
    private List<String> highwayCorridors;
    private List<String> commodities;

    public BuyerFilterOptionsDto() {}

    public BuyerFilterOptionsDto(List<String> districts, List<String> buyerTypes,
                                 List<String> highwayCorridors, List<String> commodities) {
        this.districts = districts;
        this.buyerTypes = buyerTypes;
        this.highwayCorridors = highwayCorridors;
        this.commodities = commodities;
    }

    public List<String> getDistricts() {
        return districts;
    }

    public void setDistricts(List<String> districts) {
        this.districts = districts;
    }

    public List<String> getBuyerTypes() {
        return buyerTypes;
    }

    public void setBuyerTypes(List<String> buyerTypes) {
        this.buyerTypes = buyerTypes;
    }

    public List<String> getHighwayCorridors() {
        return highwayCorridors;
    }

    public void setHighwayCorridors(List<String> highwayCorridors) {
        this.highwayCorridors = highwayCorridors;
    }

    public List<String> getCommodities() {
        return commodities;
    }

    public void setCommodities(List<String> commodities) {
        this.commodities = commodities;
    }
}
