package com.mandiwise.admin.dto;

import java.util.ArrayList;
import java.util.List;

public class AdminOverviewResponseDto {

    private long totalMarketObservations;
    private long freshObservationsCount;
    private long acceptableObservationsCount;
    private long staleObservationsCount;
    private long activeMarketsCount;
    private long totalMarketsCount;
    private long activeCommoditiesCount;
    private long totalCommoditiesCount;
    private List<IngestionBatchDto> recentBatches = new ArrayList<>();
    private List<AuditLogDto> recentAuditLogs = new ArrayList<>();

    public AdminOverviewResponseDto() {}

    public long getTotalMarketObservations() { return totalMarketObservations; }
    public void setTotalMarketObservations(long totalMarketObservations) { this.totalMarketObservations = totalMarketObservations; }

    public long getFreshObservationsCount() { return freshObservationsCount; }
    public void setFreshObservationsCount(long freshObservationsCount) { this.freshObservationsCount = freshObservationsCount; }

    public long getAcceptableObservationsCount() { return acceptableObservationsCount; }
    public void setAcceptableObservationsCount(long acceptableObservationsCount) { this.acceptableObservationsCount = acceptableObservationsCount; }

    public long getStaleObservationsCount() { return staleObservationsCount; }
    public void setStaleObservationsCount(long staleObservationsCount) { this.staleObservationsCount = staleObservationsCount; }

    public long getActiveMarketsCount() { return activeMarketsCount; }
    public void setActiveMarketsCount(long activeMarketsCount) { this.activeMarketsCount = activeMarketsCount; }

    public long getTotalMarketsCount() { return totalMarketsCount; }
    public void setTotalMarketsCount(long totalMarketsCount) { this.totalMarketsCount = totalMarketsCount; }

    public long getActiveCommoditiesCount() { return activeCommoditiesCount; }
    public void setActiveCommoditiesCount(long activeCommoditiesCount) { this.activeCommoditiesCount = activeCommoditiesCount; }

    public long getTotalCommoditiesCount() { return totalCommoditiesCount; }
    public void setTotalCommoditiesCount(long totalCommoditiesCount) { this.totalCommoditiesCount = totalCommoditiesCount; }

    public List<IngestionBatchDto> getRecentBatches() { return recentBatches; }
    public void setRecentBatches(List<IngestionBatchDto> recentBatches) { this.recentBatches = recentBatches; }

    public List<AuditLogDto> getRecentAuditLogs() { return recentAuditLogs; }
    public void setRecentAuditLogs(List<AuditLogDto> recentAuditLogs) { this.recentAuditLogs = recentAuditLogs; }
}
