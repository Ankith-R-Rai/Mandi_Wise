export interface IngestionBatch {
  id: string;
  dataSourceName: string;
  batchStatus: string;
  recordsProcessed: number;
  recordsAccepted: number;
  recordsRejected: number;
  startedAt: string;
  completedAt: string | null;
  errorLog: string | null;
}

export interface AuditLogItem {
  id: string;
  actorEmail: string;
  actionType: string;
  targetEntity: string;
  targetId: string | null;
  summary: string;
  createdAt: string;
}

export interface AdminOverview {
  totalMarketObservations: number;
  freshObservationsCount: number;
  acceptableObservationsCount: number;
  staleObservationsCount: number;
  activeMarketsCount: number;
  totalMarketsCount: number;
  activeCommoditiesCount: number;
  totalCommoditiesCount: number;
  recentBatches: IngestionBatch[];
  recentAuditLogs: AuditLogItem[];
}

export interface AdminMarket {
  id: string;
  name: string;
  normalizedName: string;
  district: string;
  state: string;
  latitude: number | null;
  longitude: number | null;
  address: string | null;
  active: boolean;
}

export interface AdminCommodity {
  id: string;
  name: string;
  normalizedName: string;
  kannadaName: string | null;
  category: string | null;
  standardUnit: string;
  active: boolean;
}

export interface AdminMarketRequest {
  name: string;
  district: string;
  state?: string;
  address?: string;
}

export interface AdminCommodityRequest {
  name: string;
  kannadaName?: string;
  category?: string;
  standardUnit?: string;
}
