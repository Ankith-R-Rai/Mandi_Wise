package com.mandiwise.market.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.DataSource;
import com.mandiwise.market.entity.FreshnessStatus;
import com.mandiwise.market.entity.IngestionBatch;
import com.mandiwise.market.entity.Market;
import com.mandiwise.market.entity.MarketPrice;
import com.mandiwise.market.entity.ValidationStatus;
import com.mandiwise.market.repository.IngestionBatchRepository;
import com.mandiwise.market.repository.MarketPriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class LiveMarketIngestionService {

    private static final Logger log = LoggerFactory.getLogger(LiveMarketIngestionService.class);
    private static final DateTimeFormatter DATA_GOV_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final List<String> CORE_CROPS = List.of("Tomato", "Onion", "Potato");

    private final MarketPriceRepository marketPriceRepository;
    private final IngestionBatchRepository ingestionBatchRepository;
    private final CanonicalDataSeeder canonicalDataSeeder;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    private final boolean enabled;
    private final String apiKey;
    private final String resourceId;
    private final String varietyResourceId;
    private final String baseUrl;

    public LiveMarketIngestionService(
            MarketPriceRepository marketPriceRepository,
            IngestionBatchRepository ingestionBatchRepository,
            CanonicalDataSeeder canonicalDataSeeder,
            ObjectMapper objectMapper,
            @Value("${mandiwise.ingestion.data-gov.enabled:false}") boolean enabled,
            @Value("${mandiwise.ingestion.data-gov.api-key:}") String apiKey,
            @Value("${mandiwise.ingestion.data-gov.resource-id:9ef84268-d588-465a-a308-a864a43d0070}") String resourceId,
            @Value("${mandiwise.ingestion.data-gov.variety-resource-id:35985678-0d79-46b4-9ed6-6f13308a1d24}") String varietyResourceId,
            @Value("${mandiwise.ingestion.data-gov.base-url:https://api.data.gov.in/resource}") String baseUrl) {
        this.marketPriceRepository = marketPriceRepository;
        this.ingestionBatchRepository = ingestionBatchRepository;
        this.canonicalDataSeeder = canonicalDataSeeder;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.apiKey = apiKey;
        this.resourceId = resourceId;
        this.varietyResourceId = varietyResourceId;
        this.baseUrl = baseUrl;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(15000);
        this.restTemplate = new RestTemplate(factory);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        if (!enabled) {
            return;
        }
        try {
            fetchAndIngestLiveKarnatakaPrices();
        } catch (Exception ex) {
            log.warn("Initial live data.gov.in sync skipped/failed: {}", ex.getMessage());
        }
    }

    @Scheduled(cron = "0 0 */6 * * *")
    public void scheduledSync() {
        if (!enabled) {
            return;
        }
        try {
            fetchAndIngestLiveKarnatakaPrices();
        } catch (Exception ex) {
            log.warn("Scheduled live data.gov.in sync failed: {}", ex.getMessage());
        }
    }

    @Transactional
    public IngestionBatch fetchAndIngestLiveKarnatakaPrices() {
        if (!enabled || apiKey == null || apiKey.isBlank()) {
            return null;
        }

        DataSource dataGov = canonicalDataSeeder.resolveDataSource("data.gov.in", "PORTAL", "https://data.gov.in");
        IngestionBatch batch = new IngestionBatch(dataGov);
        batch.setBatchStatus("PROCESSING");
        batch = ingestionBatchRepository.save(batch);

        int totalProcessed = 0;
        int totalAccepted = 0;

        try {
            // 1. Daily live arrivals across Karnataka
            String dailyUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .pathSegment(resourceId)
                    .queryParam("api-key", apiKey)
                    .queryParam("format", "json")
                    .queryParam("limit", 200)
                    .queryParam("filters[state.keyword]", "Karnataka")
                    .build()
                    .toUriString();

            String rawDaily = restTemplate.getForObject(dailyUrl, String.class);
            int[] dailyCounts = ingestPayloadRecords(rawDaily, dataGov, batch);
            totalProcessed += dailyCounts[0];
            totalAccepted += dailyCounts[1];

            // 2. Ensure recent Tomato, Onion, and Potato prices from AGMARKNET variety-wise resource
            LocalDate today = LocalDate.now();
            for (String crop : CORE_CROPS) {
                for (int daysAgo = 0; daysAgo <= 3; daysAgo++) {
                    String dateParam = today.minusDays(daysAgo).format(DATA_GOV_DATE);
                    String cropUrl = UriComponentsBuilder.fromHttpUrl(baseUrl)
                            .pathSegment(varietyResourceId)
                            .queryParam("api-key", apiKey)
                            .queryParam("format", "json")
                            .queryParam("limit", 50)
                            .queryParam("filters[State]", "Karnataka")
                            .queryParam("filters[Commodity]", crop)
                            .queryParam("filters[Arrival_Date]", dateParam)
                            .build()
                            .toUriString();
                    try {
                        String rawCrop = restTemplate.getForObject(cropUrl, String.class);
                        int[] cropCounts = ingestPayloadRecords(rawCrop, dataGov, batch);
                        totalProcessed += cropCounts[0];
                        totalAccepted += cropCounts[1];
                        if (cropCounts[1] > 0) {
                            break;
                        }
                    } catch (Exception cropEx) {
                        log.debug("Skipped variety fetch for {} on {}: {}", crop, dateParam, cropEx.getMessage());
                    }
                }
            }

            batch.setRecordsProcessed(totalProcessed);
            batch.setRecordsAccepted(totalAccepted);
            batch.setRecordsRejected(totalProcessed - totalAccepted);
            batch.setBatchStatus("COMPLETED");
            batch.setCompletedAt(OffsetDateTime.now());
            IngestionBatch saved = ingestionBatchRepository.save(batch);
            log.info("Live data.gov.in sync completed: processed={}, accepted={}, rejected={}",
                    saved.getRecordsProcessed(), saved.getRecordsAccepted(), saved.getRecordsRejected());
            return saved;
        } catch (Exception ex) {
            batch.setRecordsProcessed(totalProcessed);
            batch.setRecordsAccepted(totalAccepted);
            batch.setRecordsRejected(totalProcessed - totalAccepted);
            batch.setBatchStatus("FAILED");
            batch.setErrorLog(ex.getMessage());
            batch.setCompletedAt(OffsetDateTime.now());
            log.warn("Live data.gov.in fetch failed: {}", ex.getMessage());
            return ingestionBatchRepository.save(batch);
        }
    }

    @Transactional
    public IngestionBatch ingestPayloadJson(String rawJson, DataSource dataGov, IngestionBatch batch) throws Exception {
        int[] counts = ingestPayloadRecords(rawJson, dataGov, batch);
        batch.setRecordsProcessed(counts[0]);
        batch.setRecordsAccepted(counts[1]);
        batch.setRecordsRejected(counts[0] - counts[1]);
        batch.setBatchStatus("COMPLETED");
        batch.setCompletedAt(OffsetDateTime.now());
        return ingestionBatchRepository.save(batch);
    }

    private int[] ingestPayloadRecords(String rawJson, DataSource dataGov, IngestionBatch batch) throws Exception {
        if (rawJson == null || rawJson.isBlank()) {
            return new int[]{0, 0};
        }
        JsonNode root = objectMapper.readTree(rawJson);
        JsonNode records = root.path("records");
        if (!records.isArray()) {
            return new int[]{0, 0};
        }

        int processed = 0;
        int accepted = 0;
        for (JsonNode rec : records) {
            processed++;
            try {
                String commodityName = readText(rec, "commodity", "Commodity");
                String marketName = readText(rec, "market", "Market");
                String district = readText(rec, "district", "District");
                String state = readText(rec, "state", "State");
                if (state.isEmpty()) state = "Karnataka";
                String variety = readText(rec, "variety", "Variety");
                if (variety.isEmpty()) variety = null;
                String dateStr = readText(rec, "arrival_date", "Arrival_Date");

                double modalDouble = readDouble(rec, "modal_price", "Modal_Price", 0);
                if (commodityName.isEmpty() || marketName.isEmpty() || district.isEmpty()
                        || dateStr.isEmpty() || modalDouble <= 0) {
                    continue;
                }
                double minDouble = readDouble(rec, "min_price", "Min_Price", modalDouble);
                double maxDouble = readDouble(rec, "max_price", "Max_Price", modalDouble);
                if (minDouble <= 0) minDouble = modalDouble;
                if (maxDouble <= 0) maxDouble = modalDouble;

                LocalDate observationDate = parseArrivalDate(dateStr);
                Commodity commodity = canonicalDataSeeder.resolveCommodity(commodityName);
                Market market = canonicalDataSeeder.resolveMarket(marketName, district, state);
                FreshnessStatus freshness = canonicalDataSeeder.calculateFreshness(observationDate);

                Optional<MarketPrice> existing = marketPriceRepository.findObservation(
                        commodity.getId(), market.getId(), observationDate, variety);

                MarketPrice price = existing.orElseGet(MarketPrice::new);
                price.setCommodity(commodity);
                price.setMarket(market);
                price.setDataSource(dataGov);
                price.setBatch(batch);
                price.setObservationDate(observationDate);
                price.setVariety(variety);
                price.setMinPrice(BigDecimal.valueOf(minDouble));
                price.setMaxPrice(BigDecimal.valueOf(maxDouble));
                price.setModalPrice(BigDecimal.valueOf(modalDouble));
                price.setPriceUnit("INR_PER_QUINTAL");
                price.setFreshnessStatus(freshness);
                price.setValidationStatus(ValidationStatus.VALIDATED);
                marketPriceRepository.save(price);
                accepted++;
            } catch (Exception ex) {
                log.debug("Skipped live record {}: {}", processed, ex.getMessage());
            }
        }
        return new int[]{processed, accepted};
    }

    private String readText(JsonNode rec, String lowerKey, String pascalKey) {
        if (rec.hasNonNull(lowerKey)) return rec.path(lowerKey).asText("").trim();
        if (rec.hasNonNull(pascalKey)) return rec.path(pascalKey).asText("").trim();
        return "";
    }

    private double readDouble(JsonNode rec, String lowerKey, String pascalKey, double fallback) {
        if (rec.hasNonNull(lowerKey)) return rec.path(lowerKey).asDouble(fallback);
        if (rec.hasNonNull(pascalKey)) return rec.path(pascalKey).asDouble(fallback);
        return fallback;
    }

    private LocalDate parseArrivalDate(String raw) {
        if (raw.contains("/")) {
            return LocalDate.parse(raw, DATA_GOV_DATE);
        }
        return LocalDate.parse(raw);
    }
}
