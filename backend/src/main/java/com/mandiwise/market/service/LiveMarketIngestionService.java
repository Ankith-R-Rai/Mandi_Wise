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
import java.util.Optional;

@Service
public class LiveMarketIngestionService {

    private static final Logger log = LoggerFactory.getLogger(LiveMarketIngestionService.class);
    private static final DateTimeFormatter DATA_GOV_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MarketPriceRepository marketPriceRepository;
    private final IngestionBatchRepository ingestionBatchRepository;
    private final CanonicalDataSeeder canonicalDataSeeder;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    private final boolean enabled;
    private final String apiKey;
    private final String resourceId;
    private final String baseUrl;

    public LiveMarketIngestionService(
            MarketPriceRepository marketPriceRepository,
            IngestionBatchRepository ingestionBatchRepository,
            CanonicalDataSeeder canonicalDataSeeder,
            ObjectMapper objectMapper,
            @Value("${mandiwise.ingestion.data-gov.enabled:false}") boolean enabled,
            @Value("${mandiwise.ingestion.data-gov.api-key:}") String apiKey,
            @Value("${mandiwise.ingestion.data-gov.resource-id:9ef84268-d588-465a-a308-a864a43d0070}") String resourceId,
            @Value("${mandiwise.ingestion.data-gov.base-url:https://api.data.gov.in/resource}") String baseUrl) {
        this.marketPriceRepository = marketPriceRepository;
        this.ingestionBatchRepository = ingestionBatchRepository;
        this.canonicalDataSeeder = canonicalDataSeeder;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.apiKey = apiKey;
        this.resourceId = resourceId;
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

        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .pathSegment(resourceId)
                .queryParam("api-key", apiKey)
                .queryParam("format", "json")
                .queryParam("limit", 200)
                .queryParam("filters[state.keyword]", "Karnataka")
                .build()
                .toUriString();

        DataSource dataGov = canonicalDataSeeder.resolveDataSource("data.gov.in", "PORTAL", "https://data.gov.in");
        IngestionBatch batch = new IngestionBatch(dataGov);
        batch.setBatchStatus("PROCESSING");
        batch = ingestionBatchRepository.save(batch);

        try {
            String rawJson = restTemplate.getForObject(url, String.class);
            IngestionBatch result = ingestPayloadJson(rawJson, dataGov, batch);
            log.info("Live data.gov.in sync completed: processed={}, accepted={}, rejected={}",
                    result.getRecordsProcessed(), result.getRecordsAccepted(), result.getRecordsRejected());
            return result;
        } catch (Exception ex) {
            batch.setBatchStatus("FAILED");
            batch.setErrorLog(ex.getMessage());
            batch.setCompletedAt(OffsetDateTime.now());
            log.warn("Live data.gov.in fetch failed: {}", ex.getMessage());
            return ingestionBatchRepository.save(batch);
        }
    }

    @Transactional
    public IngestionBatch ingestPayloadJson(String rawJson, DataSource dataGov, IngestionBatch batch) throws Exception {
        JsonNode root = objectMapper.readTree(rawJson);
        JsonNode records = root.path("records");
        if (!records.isArray()) {
            batch.setBatchStatus("FAILED");
            batch.setErrorLog("Missing 'records' array in data.gov.in response");
            batch.setCompletedAt(OffsetDateTime.now());
            return ingestionBatchRepository.save(batch);
        }

        int processed = 0;
        int accepted = 0;
        for (JsonNode rec : records) {
            processed++;
            try {
                String commodityName = rec.path("commodity").asText("").trim();
                String marketName = rec.path("market").asText("").trim();
                String district = rec.path("district").asText("").trim();
                String state = rec.path("state").asText("Karnataka").trim();
                String variety = rec.hasNonNull("variety") ? rec.path("variety").asText("").trim() : null;
                if (variety != null && variety.isEmpty()) {
                    variety = null;
                }
                String dateStr = rec.path("arrival_date").asText("").trim();

                double modalDouble = rec.path("modal_price").asDouble(0);
                if (commodityName.isEmpty() || marketName.isEmpty() || district.isEmpty()
                        || dateStr.isEmpty() || modalDouble <= 0) {
                    continue;
                }
                double minDouble = rec.path("min_price").asDouble(modalDouble);
                double maxDouble = rec.path("max_price").asDouble(modalDouble);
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

        batch.setRecordsProcessed(processed);
        batch.setRecordsAccepted(accepted);
        batch.setRecordsRejected(processed - accepted);
        batch.setBatchStatus("COMPLETED");
        batch.setCompletedAt(OffsetDateTime.now());
        return ingestionBatchRepository.save(batch);
    }

    private LocalDate parseArrivalDate(String raw) {
        if (raw.contains("/")) {
            return LocalDate.parse(raw, DATA_GOV_DATE);
        }
        return LocalDate.parse(raw);
    }
}
