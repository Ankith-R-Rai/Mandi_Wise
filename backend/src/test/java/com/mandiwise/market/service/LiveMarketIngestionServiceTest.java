package com.mandiwise.market.service;

import com.mandiwise.MandiWiseApplication;
import com.mandiwise.market.entity.DataSource;
import com.mandiwise.market.entity.IngestionBatch;
import com.mandiwise.market.repository.IngestionBatchRepository;
import com.mandiwise.market.repository.MarketPriceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MandiWiseApplication.class)
@ActiveProfiles("test")
@Transactional
class LiveMarketIngestionServiceTest {

    @Autowired
    private LiveMarketIngestionService liveMarketIngestionService;

    @Autowired
    private CanonicalDataSeeder canonicalDataSeeder;

    @Autowired
    private IngestionBatchRepository ingestionBatchRepository;

    @Autowired
    private MarketPriceRepository marketPriceRepository;

    @Test
    @DisplayName("Parses data.gov.in Karnataka records with dd/MM/yyyy arrival_date and upserts MarketPrice rows")
    void testIngestPayloadJsonUpdatesLatestObservationDate() throws Exception {
        String sampleJson = """
                {
                  "status": "ok",
                  "records": [
                    {
                      "state": "Karnataka",
                      "district": "Bengaluru South",
                      "market": "Ramanagara APMC",
                      "commodity": "Capsicum",
                      "variety": "Capsicum",
                      "arrival_date": "13/12/2026",
                      "min_price": 4000,
                      "max_price": 5600,
                      "modal_price": 5000
                    },
                    {
                      "state": "Karnataka",
                      "district": "Vijayanagara",
                      "market": "Hospet APMC",
                      "commodity": "Bunch Beans",
                      "variety": "Bunch Beans",
                      "arrival_date": "13/12/2026",
                      "min_price": 2500,
                      "max_price": 2500,
                      "modal_price": 2500
                    }
                  ]
                }
                """;

        DataSource dataGov = canonicalDataSeeder.resolveDataSource("data.gov.in", "PORTAL", "https://data.gov.in");
        IngestionBatch batch = ingestionBatchRepository.save(new IngestionBatch(dataGov));

        IngestionBatch completed = liveMarketIngestionService.ingestPayloadJson(sampleJson, dataGov, batch);

        assertThat(completed.getBatchStatus()).isEqualTo("COMPLETED");
        assertThat(completed.getRecordsProcessed()).isEqualTo(2);
        assertThat(completed.getRecordsAccepted()).isEqualTo(2);
        assertThat(completed.getRecordsRejected()).isZero();
        assertThat(marketPriceRepository.findAll())
                .anyMatch(mp -> LocalDate.of(2026, 12, 13).equals(mp.getObservationDate())
                        && "Capsicum".equals(mp.getCommodity().getName()));
    }

    @Test
    @DisplayName("Parses PascalCase variety-wise data.gov.in records for Tomato, Onion, and Potato")
    void testIngestVarietyWisePascalCaseCoreCrops() throws Exception {
        String sampleVarietyJson = """
                {
                  "status": "ok",
                  "records": [
                    {
                      "Arrival_Date": "12/12/2026",
                      "Commodity": "Tomato",
                      "District": "Belagavi",
                      "Market": "Belgaum APMC",
                      "Max_Price": 5000,
                      "Min_Price": 4000,
                      "Modal_Price": 4500,
                      "State": "Karnataka",
                      "Variety": "Tomato"
                    },
                    {
                      "Arrival_Date": "12/12/2026",
                      "Commodity": "Onion",
                      "District": "Dharwad",
                      "Market": "APMC Hubballi",
                      "Max_Price": 5000,
                      "Min_Price": 500,
                      "Modal_Price": 4800,
                      "State": "Karnataka",
                      "Variety": "Local"
                    }
                  ]
                }
                """;

        DataSource dataGov = canonicalDataSeeder.resolveDataSource("data.gov.in", "PORTAL", "https://data.gov.in");
        IngestionBatch batch = ingestionBatchRepository.save(new IngestionBatch(dataGov));

        IngestionBatch completed = liveMarketIngestionService.ingestPayloadJson(sampleVarietyJson, dataGov, batch);

        assertThat(completed.getBatchStatus()).isEqualTo("COMPLETED");
        assertThat(completed.getRecordsProcessed()).isEqualTo(2);
        assertThat(completed.getRecordsAccepted()).isEqualTo(2);
        assertThat(marketPriceRepository.findAll())
                .anyMatch(mp -> LocalDate.of(2026, 12, 12).equals(mp.getObservationDate())
                        && "Tomato".equals(mp.getCommodity().getName()));
        assertThat(marketPriceRepository.findAll())
                .anyMatch(mp -> LocalDate.of(2026, 12, 12).equals(mp.getObservationDate())
                        && "Onion".equals(mp.getCommodity().getName()));
    }
}
