package com.mandiwise.admin.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public class IngestionBatchDto {

    private UUID id;
    private String dataSourceName;
    private String batchStatus;
    private int recordsProcessed;
    private int recordsAccepted;
    private int recordsRejected;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
    private String errorLog;

    public IngestionBatchDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getDataSourceName() { return dataSourceName; }
    public void setDataSourceName(String dataSourceName) { this.dataSourceName = dataSourceName; }

    public String getBatchStatus() { return batchStatus; }
    public void setBatchStatus(String batchStatus) { this.batchStatus = batchStatus; }

    public int getRecordsProcessed() { return recordsProcessed; }
    public void setRecordsProcessed(int recordsProcessed) { this.recordsProcessed = recordsProcessed; }

    public int getRecordsAccepted() { return recordsAccepted; }
    public void setRecordsAccepted(int recordsAccepted) { this.recordsAccepted = recordsAccepted; }

    public int getRecordsRejected() { return recordsRejected; }
    public void setRecordsRejected(int recordsRejected) { this.recordsRejected = recordsRejected; }

    public OffsetDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(OffsetDateTime startedAt) { this.startedAt = startedAt; }

    public OffsetDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }

    public String getErrorLog() { return errorLog; }
    public void setErrorLog(String errorLog) { this.errorLog = errorLog; }
}
