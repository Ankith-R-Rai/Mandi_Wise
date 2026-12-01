package com.mandiwise.scheme.dto;

import java.util.List;

public class SchemeFilterOptionsDto {

    private List<String> levels;
    private List<String> categories;
    private List<String> statuses;
    private List<String> districts;
    private List<String> crops;
    private List<String> soilTypes;
    private List<String> irrigationTypes;
    private List<String> farmerCategories;
    private List<String> seasons;

    public SchemeFilterOptionsDto() {}

    public SchemeFilterOptionsDto(List<String> levels, List<String> categories, List<String> statuses,
                                  List<String> districts, List<String> crops, List<String> soilTypes,
                                  List<String> irrigationTypes, List<String> farmerCategories, List<String> seasons) {
        this.levels = levels;
        this.categories = categories;
        this.statuses = statuses;
        this.districts = districts;
        this.crops = crops;
        this.soilTypes = soilTypes;
        this.irrigationTypes = irrigationTypes;
        this.farmerCategories = farmerCategories;
        this.seasons = seasons;
    }

    public List<String> getLevels() { return levels; }
    public void setLevels(List<String> levels) { this.levels = levels; }

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }

    public List<String> getStatuses() { return statuses; }
    public void setStatuses(List<String> statuses) { this.statuses = statuses; }

    public List<String> getDistricts() { return districts; }
    public void setDistricts(List<String> districts) { this.districts = districts; }

    public List<String> getCrops() { return crops; }
    public void setCrops(List<String> crops) { this.crops = crops; }

    public List<String> getSoilTypes() { return soilTypes; }
    public void setSoilTypes(List<String> soilTypes) { this.soilTypes = soilTypes; }

    public List<String> getIrrigationTypes() { return irrigationTypes; }
    public void setIrrigationTypes(List<String> irrigationTypes) { this.irrigationTypes = irrigationTypes; }

    public List<String> getFarmerCategories() { return farmerCategories; }
    public void setFarmerCategories(List<String> farmerCategories) { this.farmerCategories = farmerCategories; }

    public List<String> getSeasons() { return seasons; }
    public void setSeasons(List<String> seasons) { this.seasons = seasons; }
}
