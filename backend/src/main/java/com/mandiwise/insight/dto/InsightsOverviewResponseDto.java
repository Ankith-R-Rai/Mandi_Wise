package com.mandiwise.insight.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InsightsOverviewResponseDto {

    private List<AgriculturalInsightDto> insights = new ArrayList<>();
    private Map<String, String> activeContextUsed = new LinkedHashMap<>();
    private List<String> missingContextNotices = new ArrayList<>();
    private String advisoryDisclaimer;

    public InsightsOverviewResponseDto() {}

    public List<AgriculturalInsightDto> getInsights() { return insights; }
    public void setInsights(List<AgriculturalInsightDto> insights) { this.insights = insights; }

    public Map<String, String> getActiveContextUsed() { return activeContextUsed; }
    public void setActiveContextUsed(Map<String, String> activeContextUsed) { this.activeContextUsed = activeContextUsed; }

    public List<String> getMissingContextNotices() { return missingContextNotices; }
    public void setMissingContextNotices(List<String> missingContextNotices) { this.missingContextNotices = missingContextNotices; }

    public String getAdvisoryDisclaimer() { return advisoryDisclaimer; }
    public void setAdvisoryDisclaimer(String advisoryDisclaimer) { this.advisoryDisclaimer = advisoryDisclaimer; }
}
