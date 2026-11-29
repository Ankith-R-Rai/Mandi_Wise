package com.mandiwise.buyer;

import com.mandiwise.buyer.dto.DealAuditRequestDto;
import com.mandiwise.buyer.dto.DealAuditResponseDto;
import com.mandiwise.buyer.dto.RouteBuyerResponseDto;
import com.mandiwise.buyer.entity.Buyer;
import com.mandiwise.buyer.entity.BuyerCommodity;
import com.mandiwise.buyer.entity.BuyerCommodityId;
import com.mandiwise.buyer.repository.BuyerCommodityRepository;
import com.mandiwise.buyer.repository.BuyerRepository;
import com.mandiwise.buyer.service.BuyerService;
import com.mandiwise.buyer.service.HighwayCorridorService;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.repository.CommodityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuyerServiceTest {

    @Mock
    private BuyerRepository buyerRepository;

    @Mock
    private BuyerCommodityRepository buyerCommodityRepository;

    @Mock
    private CommodityRepository commodityRepository;

    private HighwayCorridorService highwayCorridorService;
    private BuyerService buyerService;

    @BeforeEach
    void setUp() {
        highwayCorridorService = new HighwayCorridorService();
        buyerService = new BuyerService(buyerRepository, buyerCommodityRepository, highwayCorridorService, commodityRepository);
    }

    @Test
    @DisplayName("HighwayCorridorService resolves NH-75 corridor for Kolar to Bengaluru Urban")
    void testHighwayCorridorResolution() {
        HighwayCorridorService.CorridorRoute route = highwayCorridorService.findCorridorRoute("Kolar", "Bengaluru Urban");

        assertThat(route.getCorridorName()).isEqualTo("NH-75");
        assertThat(route.getFullPath()).contains("kolar", "bengaluru rural", "bengaluru urban");
        assertThat(route.getTotalDistanceKm()).isGreaterThanOrEqualTo(65.0);
    }

    @Test
    @DisplayName("BuyerService partitions route buyers into origin, en_route, and destination")
    void testRouteBuyersPartitioning() {
        Commodity tomato = new Commodity();
        tomato.setId(UUID.randomUUID());
        tomato.setName("Tomato");
        tomato.setNormalizedName("tomato");

        Buyer originBuyer = new Buyer();
        originBuyer.setId(UUID.randomUUID());
        originBuyer.setName("Kolar Highway Collection Hub");
        originBuyer.setDistrict("Kolar");
        originBuyer.setHighwayCorridor("NH-75");
        originBuyer.setVerificationStatus("VERIFIED");

        BuyerCommodity bc1 = new BuyerCommodity();
        bc1.setId(new BuyerCommodityId(originBuyer.getId(), tomato.getId()));
        bc1.setBuyer(originBuyer);
        bc1.setCommodity(tomato);
        bc1.setQuotedPricePerKg(new BigDecimal("26.50"));
        bc1.setBuyingCapacityKg(250);
        originBuyer.setBuyerCommodities(List.of(bc1));

        Buyer enRouteBuyer = new Buyer();
        enRouteBuyer.setId(UUID.randomUUID());
        enRouteBuyer.setName("Hoskote Toll Agro Processor");
        enRouteBuyer.setDistrict("Bengaluru Rural");
        enRouteBuyer.setHighwayCorridor("NH-75");
        enRouteBuyer.setVerificationStatus("VERIFIED");

        BuyerCommodity bc2 = new BuyerCommodity();
        bc2.setId(new BuyerCommodityId(enRouteBuyer.getId(), tomato.getId()));
        bc2.setBuyer(enRouteBuyer);
        bc2.setCommodity(tomato);
        bc2.setQuotedPricePerKg(new BigDecimal("27.50"));
        bc2.setBuyingCapacityKg(200);
        enRouteBuyer.setBuyerCommodities(List.of(bc2));

        Buyer destBuyer = new Buyer();
        destBuyer.setId(UUID.randomUUID());
        destBuyer.setName("Whitefield Kitchens & Catering");
        destBuyer.setDistrict("Bengaluru Urban");
        destBuyer.setHighwayCorridor("NH-75");
        destBuyer.setVerificationStatus("VERIFIED");

        BuyerCommodity bc3 = new BuyerCommodity();
        bc3.setId(new BuyerCommodityId(destBuyer.getId(), tomato.getId()));
        bc3.setBuyer(destBuyer);
        bc3.setCommodity(tomato);
        bc3.setQuotedPricePerKg(new BigDecimal("28.00"));
        bc3.setBuyingCapacityKg(350);
        destBuyer.setBuyerCommodities(List.of(bc3));

        when(buyerRepository.findByDistrictsWithCommodities(anyList()))
                .thenReturn(List.of(originBuyer, enRouteBuyer, destBuyer));

        RouteBuyerResponseDto response = buyerService.getRouteBuyers(
                "Kolar", "Bengaluru Urban", "Tomato", 1000.0, null
        );

        assertThat(response.getOriginBuyers()).hasSize(1);
        assertThat(response.getOriginBuyers().get(0).getName()).isEqualTo("Kolar Highway Collection Hub");

        assertThat(response.getEnRouteBuyers()).hasSize(1);
        assertThat(response.getEnRouteBuyers().get(0).getName()).isEqualTo("Hoskote Toll Agro Processor");

        assertThat(response.getDestinationBuyers()).hasSize(1);
        assertThat(response.getDestinationBuyers().get(0).getName()).isEqualTo("Whitefield Kitchens & Catering");

        assertThat(response.getTotalBuyersFound()).isEqualTo(3);
        assertThat(response.getMandiModalPricePerKg()).isEqualByComparingTo(new BigDecimal("22.00"));
    }

    @Test
    @DisplayName("calculateDealAudit calculates split-lot partial sale and mandi remainder earnings accurately")
    void testDealAuditCalculation() {
        UUID buyerId = UUID.randomUUID();
        Buyer buyer = new Buyer();
        buyer.setId(buyerId);
        buyer.setName("Hoskote Dhaba & Highway Kitchen");
        buyer.setBuyerType("RESTAURANT_DHABA");
        buyer.setDistrict("Bengaluru Rural");
        buyer.setHighwayCorridor("NH-75");
        buyer.setVerificationStatus("VERIFIED");

        Commodity tomato = new Commodity();
        tomato.setName("Tomato");
        tomato.setNormalizedName("tomato");

        BuyerCommodity bc = new BuyerCommodity();
        bc.setBuyer(buyer);
        bc.setCommodity(tomato);
        bc.setQuotedPricePerKg(new BigDecimal("27.50"));
        bc.setBuyingCapacityKg(200); // 200 kg realistic dhaba capacity
        buyer.setBuyerCommodities(List.of(bc));

        when(buyerRepository.findById(buyerId)).thenReturn(Optional.of(buyer));

        DealAuditRequestDto req = new DealAuditRequestDto();
        req.setBuyerId(buyerId);
        req.setCommodityName("Tomato");
        req.setQuantityKg(1000.0); // 1,000 kg total lot
        req.setBuyerVolumeKg(200.0); // 200 kg sold to dhaba, 800 kg to mandi
        req.setOriginDistrict("Kolar");
        req.setDestinationDistrict("Bengaluru Urban");
        req.setNegotiatedPricePerKg(new BigDecimal("27.50"));
        req.setTransportRatePerKm(4.5);

        DealAuditResponseDto audit = buyerService.calculateDealAudit(req);

        assertThat(audit.getBuyerName()).isEqualTo("Hoskote Dhaba & Highway Kitchen");
        assertThat(audit.getTotalLotKg()).isEqualTo(1000.0);
        assertThat(audit.getBuyerVolumeKg()).isEqualTo(200.0);
        assertThat(audit.getMandiVolumeKg()).isEqualTo(800.0);

        // Baseline: 1000 kg @ 22 = 22,000 gross
        assertThat(audit.getMandiGrossRevenue()).isEqualByComparingTo(new BigDecimal("22000.00"));

        // Hybrid: 200 kg @ 27.50 (= 5,500) + 800 kg @ 22 (= 17,600) = 23,100 gross (+1,100 revenue boost)
        assertThat(audit.getBuyerPortionGrossRevenue()).isEqualByComparingTo(new BigDecimal("5500.00"));
        assertThat(audit.getMandiPortionGrossRevenue()).isEqualByComparingTo(new BigDecimal("17600.00"));
        assertThat(audit.getHybridTotalGrossRevenue()).isEqualByComparingTo(new BigDecimal("23100.00"));
        assertThat(audit.getGrossRevenueBoost()).isEqualByComparingTo(new BigDecimal("1100.00"));

        // Cess: Baseline cess = 3.5% of 22,000 = 770. Hybrid cess = 3.5% of 17,600 = 616. Cess saved = 154
        assertThat(audit.getMandiApmcCessAndCommission()).isEqualByComparingTo(new BigDecimal("770.00"));
        assertThat(audit.getHybridMandiCess()).isEqualByComparingTo(new BigDecimal("616.00"));
        assertThat(audit.getCommissionSavings()).isEqualByComparingTo(new BigDecimal("154.00"));

        // Net Advantage: 1,100 + 154 = +1,254.00
        assertThat(audit.getNetFarmerAdvantage()).isEqualByComparingTo(new BigDecimal("1254.00"));
        assertThat(audit.isDirectDealBetter()).isTrue();
        assertThat(audit.getAuditSummary()).contains("By selling a partial volume of 200 kg to Hoskote Dhaba & Highway Kitchen");
    }
}
