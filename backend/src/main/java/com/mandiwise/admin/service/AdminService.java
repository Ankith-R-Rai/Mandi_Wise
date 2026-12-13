package com.mandiwise.admin.service;

import com.mandiwise.admin.dto.*;
import com.mandiwise.admin.entity.AuditLog;
import com.mandiwise.admin.repository.AuditLogRepository;
import com.mandiwise.common.exception.ResourceNotFoundException;
import com.mandiwise.entity.User;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.IngestionBatch;
import com.mandiwise.market.entity.Market;
import com.mandiwise.market.entity.MarketPrice;
import com.mandiwise.market.repository.CommodityRepository;
import com.mandiwise.market.repository.IngestionBatchRepository;
import com.mandiwise.market.repository.MarketPriceRepository;
import com.mandiwise.market.repository.MarketRepository;
import com.mandiwise.market.service.CanonicalDataSeeder;
import com.mandiwise.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final IngestionBatchRepository batchRepository;
    private final MarketRepository marketRepository;
    private final CommodityRepository commodityRepository;
    private final MarketPriceRepository marketPriceRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final CanonicalDataSeeder canonicalDataSeeder;

    public AdminService(
            IngestionBatchRepository batchRepository,
            MarketRepository marketRepository,
            CommodityRepository commodityRepository,
            MarketPriceRepository marketPriceRepository,
            AuditLogRepository auditLogRepository,
            UserRepository userRepository,
            CanonicalDataSeeder canonicalDataSeeder) {
        this.batchRepository = batchRepository;
        this.marketRepository = marketRepository;
        this.commodityRepository = commodityRepository;
        this.marketPriceRepository = marketPriceRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.canonicalDataSeeder = canonicalDataSeeder;
    }

    @Transactional(readOnly = true)
    public AdminOverviewResponseDto getOverview() {
        List<MarketPrice> prices = marketPriceRepository.findAll();
        long fresh = 0;
        long acceptable = 0;
        long stale = 0;
        LocalDate today = LocalDate.now();
        for (MarketPrice mp : prices) {
            if (mp.getObservationDate() == null) {
                stale++;
                continue;
            }
            long days = Math.abs(ChronoUnit.DAYS.between(mp.getObservationDate(), today));
            if (days <= 7) fresh++;
            else if (days <= 30) acceptable++;
            else stale++;
        }

        List<Market> markets = marketRepository.findAll();
        List<Commodity> commodities = commodityRepository.findAll();

        AdminOverviewResponseDto dto = new AdminOverviewResponseDto();
        dto.setTotalMarketObservations(prices.size());
        dto.setFreshObservationsCount(fresh);
        dto.setAcceptableObservationsCount(acceptable);
        dto.setStaleObservationsCount(stale);
        dto.setTotalMarketsCount(markets.size());
        dto.setActiveMarketsCount(markets.stream().filter(Market::isActive).count());
        dto.setTotalCommoditiesCount(commodities.size());
        dto.setActiveCommoditiesCount(commodities.stream().filter(Commodity::isActive).count());
        dto.setRecentBatches(batchRepository.findTop10ByOrderByStartedAtDesc().stream()
                .map(this::toBatchDto)
                .collect(Collectors.toList()));
        dto.setRecentAuditLogs(auditLogRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(this::toAuditDto)
                .collect(Collectors.toList()));
        return dto;
    }

    @Transactional
    public int triggerCanonicalSync(String actorEmail) {
        int processed = canonicalDataSeeder.seedCanonicalData();
        canonicalDataSeeder.ensureMarketCoordinates();
        recordAudit(actorEmail, "INGESTION_SYNC", "INGESTION_BATCH", "canonical",
                "Executed manual canonical market data sync (" + processed + " records synchronized).");
        return processed;
    }

    @Transactional(readOnly = true)
    public List<Market> getAllMarkets() {
        return marketRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Transactional
    public Market createMarket(AdminMarketRequest req, String actorEmail) {
        String name = req.getName().trim();
        String normalized = normalizeKey(name);
        String district = req.getDistrict().trim();
        String state = (req.getState() != null && !req.getState().isBlank()) ? req.getState().trim() : "Karnataka";

        if (marketRepository.findByNormalizedNameAndDistrictAndState(normalized, district, state).isPresent()) {
            throw new IllegalStateException("Market '" + name + "' already exists in " + district + ", " + state);
        }

        Market market = new Market(name, normalized, district, state);
        market.setLatitude(req.getLatitude());
        market.setLongitude(req.getLongitude());
        market.setAddress(req.getAddress() != null ? req.getAddress().trim() : null);
        market.setActive(true);

        Market saved = marketRepository.save(market);
        recordAudit(actorEmail, "CREATE_MARKET", "MARKET", saved.getId().toString(),
                "Created APMC market '" + saved.getName() + "' (" + saved.getDistrict() + ")");
        return saved;
    }

    @Transactional
    public Market toggleMarketStatus(UUID id, String actorEmail) {
        Market market = marketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found with id: " + id));
        market.setActive(!market.isActive());
        Market saved = marketRepository.save(market);
        recordAudit(actorEmail, "TOGGLE_MARKET", "MARKET", saved.getId().toString(),
                (saved.isActive() ? "Activated" : "Deactivated") + " market '" + saved.getName() + "'");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Commodity> getAllCommodities() {
        return commodityRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Transactional
    public Commodity createCommodity(AdminCommodityRequest req, String actorEmail) {
        String name = req.getName().trim();
        String normalized = normalizeKey(name);

        if (commodityRepository.findByNormalizedName(normalized).isPresent()) {
            throw new IllegalStateException("Commodity '" + name + "' already exists");
        }

        Commodity commodity = new Commodity(
                name,
                normalized,
                req.getKannadaName() != null ? req.getKannadaName().trim() : null,
                req.getCategory() != null ? req.getCategory().trim() : "Vegetables");
        commodity.setStandardUnit(
                req.getStandardUnit() != null && !req.getStandardUnit().isBlank()
                        ? req.getStandardUnit().trim().toUpperCase(Locale.ROOT)
                        : "QUINTAL");
        commodity.setActive(true);

        Commodity saved = commodityRepository.save(commodity);
        recordAudit(actorEmail, "CREATE_COMMODITY", "COMMODITY", saved.getId().toString(),
                "Created commodity '" + saved.getName() + "' (" + saved.getStandardUnit() + ")");
        return saved;
    }

    @Transactional
    public Commodity toggleCommodityStatus(UUID id, String actorEmail) {
        Commodity commodity = commodityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commodity not found with id: " + id));
        commodity.setActive(!commodity.isActive());
        Commodity saved = commodityRepository.save(commodity);
        recordAudit(actorEmail, "TOGGLE_COMMODITY", "COMMODITY", saved.getId().toString(),
                (saved.isActive() ? "Activated" : "Deactivated") + " commodity '" + saved.getName() + "'");
        return saved;
    }

    private void recordAudit(String actorEmail, String actionType, String targetEntity, String targetId, String summary) {
        AuditLog log = new AuditLog();
        log.setActorEmail(actorEmail != null ? actorEmail : "system");
        userRepository.findByEmail(actorEmail != null ? actorEmail.trim().toLowerCase(Locale.ROOT) : "")
                .ifPresent(u -> log.setActorUser(u));
        log.setActionType(actionType);
        log.setTargetEntity(targetEntity);
        log.setTargetId(targetId);
        log.setSummary(summary);
        auditLogRepository.save(log);
    }

    private IngestionBatchDto toBatchDto(IngestionBatch batch) {
        IngestionBatchDto dto = new IngestionBatchDto();
        dto.setId(batch.getId());
        dto.setDataSourceName(batch.getDataSource() != null ? batch.getDataSource().getName() : "Canonical");
        dto.setBatchStatus(batch.getBatchStatus());
        dto.setRecordsProcessed(batch.getRecordsProcessed());
        dto.setRecordsAccepted(batch.getRecordsAccepted());
        dto.setRecordsRejected(batch.getRecordsRejected());
        dto.setStartedAt(batch.getStartedAt());
        dto.setCompletedAt(batch.getCompletedAt());
        dto.setErrorLog(batch.getErrorLog());
        return dto;
    }

    private AuditLogDto toAuditDto(AuditLog log) {
        AuditLogDto dto = new AuditLogDto();
        dto.setId(log.getId());
        dto.setActorEmail(log.getActorEmail());
        dto.setActionType(log.getActionType());
        dto.setTargetEntity(log.getTargetEntity());
        dto.setTargetId(log.getTargetId());
        dto.setSummary(log.getSummary());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }

    private String normalizeKey(String raw) {
        return raw.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }
}
