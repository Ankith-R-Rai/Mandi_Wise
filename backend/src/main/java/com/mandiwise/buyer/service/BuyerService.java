package com.mandiwise.buyer.service;

import com.mandiwise.buyer.dto.*;
import com.mandiwise.buyer.entity.Buyer;
import com.mandiwise.buyer.entity.BuyerCommodity;
import com.mandiwise.buyer.repository.BuyerCommodityRepository;
import com.mandiwise.buyer.repository.BuyerRepository;
import com.mandiwise.common.exception.ResourceNotFoundException;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.repository.CommodityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class BuyerService {

    private final BuyerRepository buyerRepository;
    private final BuyerCommodityRepository buyerCommodityRepository;
    private final HighwayCorridorService highwayCorridorService;
    private final CommodityRepository commodityRepository;

    private static final Map<String, BigDecimal> DEFAULT_MANDI_BENCHMARKS = Map.of(
            "tomato", new BigDecimal("22.00"),
            "potato", new BigDecimal("18.00"),
            "onion", new BigDecimal("26.00"),
            "green chilli", new BigDecimal("35.00"),
            "brinjal", new BigDecimal("20.00")
    );

    public BuyerService(BuyerRepository buyerRepository,
                        BuyerCommodityRepository buyerCommodityRepository,
                        HighwayCorridorService highwayCorridorService,
                        CommodityRepository commodityRepository) {
        this.buyerRepository = buyerRepository;
        this.buyerCommodityRepository = buyerCommodityRepository;
        this.highwayCorridorService = highwayCorridorService;
        this.commodityRepository = commodityRepository;
    }

    /**
     * Discovers highway corridor commercial buyers along origin -> destination route.
     */
    public RouteBuyerResponseDto getRouteBuyers(String originDistrict,
                                                String destinationDistrict,
                                                String commodityName,
                                                Double quantityKg,
                                                String cropGrade) {
        String orig = originDistrict != null && !originDistrict.isBlank() ? originDistrict.trim() : "Kolar";
        String dest = destinationDistrict != null && !destinationDistrict.isBlank() ? destinationDistrict.trim() : "Bengaluru Urban";
        double qty = quantityKg != null && quantityKg > 0 ? quantityKg : 1000.0;

        HighwayCorridorService.CorridorRoute route = highwayCorridorService.findCorridorRoute(orig, dest);
        List<String> routeDistricts = route.getFullPath().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        List<Buyer> rawBuyers = buyerRepository.findByDistrictsWithCommodities(routeDistricts);

        RouteBuyerResponseDto response = new RouteBuyerResponseDto();
        response.setOriginDistrict(orig);
        response.setDestinationDistrict(dest);
        response.setHighwayCorridor(route.getCorridorName());
        response.setTotalRouteDistanceKm(route.getTotalDistanceKm());
        response.setCorridorWaypoints(route.getFullPath());

        // Resolve benchmark price
        String normalizedComm = commodityName != null ? commodityName.trim().toLowerCase() : "tomato";
        BigDecimal benchmarkPrice = resolveBenchmarkPrice(normalizedComm);
        response.setMandiModalPricePerKg(benchmarkPrice);

        // Baseline 100% Mandi net earnings
        BigDecimal mandiGross = benchmarkPrice.multiply(BigDecimal.valueOf(qty));
        BigDecimal mandiTransport = BigDecimal.valueOf(route.getTotalDistanceKm() * 4.5 * (qty / 1000.0))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiCess = mandiGross.multiply(new BigDecimal("0.035")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiNet = mandiGross.subtract(mandiTransport).subtract(mandiCess).setScale(2, RoundingMode.HALF_UP);
        response.setEstimatedMandiNetEarnings(mandiNet);

        List<BuyerDto> originList = new ArrayList<>();
        List<BuyerDto> enRouteList = new ArrayList<>();
        List<BuyerDto> destinationList = new ArrayList<>();

        for (Buyer b : rawBuyers) {
            // Check commodity match if specified
            if (commodityName != null && !commodityName.isBlank()) {
                boolean hasCommodity = b.getBuyerCommodities().stream().anyMatch(bc ->
                        bc.getCommodity().getNormalizedName().equalsIgnoreCase(normalizedComm) ||
                        bc.getCommodity().getName().equalsIgnoreCase(commodityName.trim())
                );
                if (!hasCommodity) continue;
            }

            // Check grade acceptance if specified
            if (cropGrade != null && !cropGrade.isBlank()) {
                boolean gradeAccepted = b.getBuyerCommodities().stream().anyMatch(bc ->
                        isGradeCompatible(cropGrade, bc.getMinGradeAccepted())
                );
                if (!gradeAccepted) continue;
            }

            BuyerDto dto = mapToDto(b, benchmarkPrice);

            String buyerDist = b.getDistrict().toLowerCase();
            if (buyerDist.equals(orig.toLowerCase())) {
                dto.setStage("ORIGIN");
                dto.setDistanceFromOriginKm(12.0);
                originList.add(dto);
            } else if (buyerDist.equals(dest.toLowerCase())) {
                dto.setStage("DESTINATION");
                dto.setDistanceFromOriginKm(Math.max(15.0, route.getTotalDistanceKm() - 8.0));
                destinationList.add(dto);
            } else {
                dto.setStage("EN_ROUTE");
                int wpIndex = routeDistricts.indexOf(buyerDist);
                double approxKm = (wpIndex > 0 && routeDistricts.size() > 1)
                        ? (route.getTotalDistanceKm() * wpIndex) / (routeDistricts.size() - 1)
                        : route.getTotalDistanceKm() / 2.0;
                dto.setDistanceFromOriginKm(Math.round(approxKm * 10.0) / 10.0);
                enRouteList.add(dto);
            }
        }

        // Sort by distance from origin
        originList.sort(Comparator.comparing(BuyerDto::getDistanceFromOriginKm, Comparator.nullsLast(Double::compareTo)));
        enRouteList.sort(Comparator.comparing(BuyerDto::getDistanceFromOriginKm, Comparator.nullsLast(Double::compareTo)));
        destinationList.sort(Comparator.comparing(BuyerDto::getDistanceFromOriginKm, Comparator.nullsLast(Double::compareTo)));

        response.setOriginBuyers(originList);
        response.setEnRouteBuyers(enRouteList);
        response.setDestinationBuyers(destinationList);
        response.setTotalBuyersFound(originList.size() + enRouteList.size() + destinationList.size());

        return response;
    }

    /**
     * Standalone browsing query with pagination and filters.
     */
    public Page<BuyerDto> getAllBuyers(String district,
                                       String buyerType,
                                       String highwayCorridor,
                                       boolean verifiedOnly,
                                       String commodityName,
                                       String searchQuery,
                                       Pageable pageable) {
        String cleanDistrict = (district != null && !district.isBlank()) ? district.trim() : null;
        String cleanBuyerType = (buyerType != null && !buyerType.isBlank()) ? buyerType.trim() : null;
        String cleanCorridor = (highwayCorridor != null && !highwayCorridor.isBlank()) ? highwayCorridor.trim() : null;
        String cleanCommodity = (commodityName != null && !commodityName.isBlank()) ? commodityName.trim() : null;
        String cleanSearch = (searchQuery != null && !searchQuery.isBlank()) ? searchQuery.trim() : null;

        BigDecimal benchmarkPrice = resolveBenchmarkPrice(cleanCommodity != null ? cleanCommodity.toLowerCase() : "tomato");

        return buyerRepository.findBuyersFiltered(
                cleanDistrict, cleanBuyerType, cleanCorridor, verifiedOnly, cleanCommodity, cleanSearch, pageable
        ).map(b -> mapToDto(b, benchmarkPrice));
    }

    /**
     * Get buyer by ID.
     */
    public BuyerDto getBuyerById(UUID id) {
        Buyer buyer = buyerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found with id: " + id));
        return mapToDto(buyer, resolveBenchmarkPrice("tomato"));
    }

    /**
     * Performs split-lot deal audit comparing 100% Mandi Auction vs Hybrid (Partial En-Route Sale + Mandi Remainder).
     */
    public DealAuditResponseDto calculateDealAudit(DealAuditRequestDto request) {
        if (request.getBuyerId() == null) {
            throw new IllegalArgumentException("Buyer ID is required for deal audit");
        }

        Buyer buyer = buyerRepository.findById(request.getBuyerId())
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found with id: " + request.getBuyerId()));

        String orig = request.getOriginDistrict() != null ? request.getOriginDistrict() : "Kolar";
        String dest = request.getDestinationDistrict() != null ? request.getDestinationDistrict() : "Bengaluru Urban";
        double totalQty = request.getQuantityKg() > 0 ? request.getQuantityKg() : 1000.0;
        double ratePerKm = request.getTransportRatePerKm() != null && request.getTransportRatePerKm() > 0
                ? request.getTransportRatePerKm()
                : 4.5;

        // Resolve commodity
        String commReq = request.getCommodityName() != null ? request.getCommodityName().trim() : "Tomato";
        Optional<BuyerCommodity> matchedCommodity = buyer.getBuyerCommodities().stream()
                .filter(bc -> bc.getCommodity().getName().equalsIgnoreCase(commReq) ||
                              bc.getCommodity().getNormalizedName().equalsIgnoreCase(commReq))
                .findFirst();

        BuyerCommodity bc = matchedCommodity.orElse(
                !buyer.getBuyerCommodities().isEmpty() ? buyer.getBuyerCommodities().get(0) : null
        );

        String commName = bc != null ? bc.getCommodity().getName() : commReq;
        BigDecimal benchmarkMandiPrice = resolveBenchmarkPrice(commName.toLowerCase());
        int buyerCapacity = bc != null ? bc.getBuyingCapacityKg() : 250;

        // Split-lot allocation: volume sold to buyer vs remainder to mandi
        double buyerVolume;
        if (request.getBuyerVolumeKg() != null && request.getBuyerVolumeKg() > 0) {
            buyerVolume = Math.min(request.getBuyerVolumeKg(), totalQty);
        } else {
            // Default: sell realistic portion (up to capacity, e.g. 200 kg out of 1000 kg)
            buyerVolume = Math.min(totalQty, buyerCapacity > 0 ? buyerCapacity : 200.0);
        }
        double mandiVolume = Math.max(0.0, totalQty - buyerVolume);

        // Quoted / Negotiated price
        BigDecimal directPrice;
        if (request.getNegotiatedPricePerKg() != null && request.getNegotiatedPricePerKg().compareTo(BigDecimal.ZERO) > 0) {
            directPrice = request.getNegotiatedPricePerKg();
        } else if (bc != null && bc.getQuotedPricePerKg() != null) {
            directPrice = bc.getQuotedPricePerKg();
        } else {
            directPrice = benchmarkMandiPrice.add(new BigDecimal("4.50"));
        }

        // Distance calculations
        HighwayCorridorService.CorridorRoute corridor = highwayCorridorService.findCorridorRoute(orig, dest);
        double distToMandi = corridor.getTotalDistanceKm();
        double distToBuyer;

        if (buyer.getDistrict().equalsIgnoreCase(orig)) {
            distToBuyer = 12.0;
        } else if (buyer.getDistrict().equalsIgnoreCase(dest)) {
            distToBuyer = distToMandi;
        } else {
            int wpIndex = corridor.getFullPath().indexOf(buyer.getDistrict().toLowerCase());
            distToBuyer = (wpIndex > 0 && corridor.getFullPath().size() > 1)
                    ? (distToMandi * wpIndex) / (corridor.getFullPath().size() - 1)
                    : distToMandi / 2.0;
        }

        // 1. BASELINE: 100% Sold at APMC Mandi
        BigDecimal mandiGross = benchmarkMandiPrice.multiply(BigDecimal.valueOf(totalQty)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiTransport = BigDecimal.valueOf(distToMandi * ratePerKm * (totalQty / 1000.0)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiCess = mandiGross.multiply(new BigDecimal("0.035")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiNet = mandiGross.subtract(mandiTransport).subtract(mandiCess).setScale(2, RoundingMode.HALF_UP);

        // 2. HYBRID STRATEGY: Partial Sold En-Route to Buyer + Remainder Sold at Mandi
        BigDecimal buyerPortionGross = directPrice.multiply(BigDecimal.valueOf(buyerVolume)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal mandiPortionGross = benchmarkMandiPrice.multiply(BigDecimal.valueOf(mandiVolume)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal hybridTotalGross = buyerPortionGross.add(mandiPortionGross).setScale(2, RoundingMode.HALF_UP);

        // Freight: if remaining volume continues to mandi, full route freight applies. If whole lot sold to buyer, freight is to buyer.
        BigDecimal hybridTransport = (mandiVolume > 0)
                ? mandiTransport
                : BigDecimal.valueOf(distToBuyer * ratePerKm * (totalQty / 1000.0)).setScale(2, RoundingMode.HALF_UP);

        // APMC Cess applies ONLY to the mandi portion (direct gate sale to buyer is legally exempt)
        BigDecimal hybridMandiCess = mandiPortionGross.multiply(new BigDecimal("0.035")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal hybridNet = hybridTotalGross.subtract(hybridTransport).subtract(hybridMandiCess).setScale(2, RoundingMode.HALF_UP);

        // 3. Net Economic Advantage
        BigDecimal netFarmerAdvantage = hybridNet.subtract(mandiNet).setScale(2, RoundingMode.HALF_UP);
        boolean isDirectDealBetter = netFarmerAdvantage.compareTo(BigDecimal.ZERO) > 0;
        BigDecimal grossBoost = hybridTotalGross.subtract(mandiGross).setScale(2, RoundingMode.HALF_UP);
        BigDecimal cessSavings = mandiCess.subtract(hybridMandiCess).setScale(2, RoundingMode.HALF_UP);

        DealAuditResponseDto response = new DealAuditResponseDto();
        response.setBuyerName(buyer.getName());
        response.setBuyerType(buyer.getBuyerType());
        response.setVerificationStatus(buyer.getVerificationStatus());
        response.setCommodityName(commName);

        response.setTotalLotKg(totalQty);
        response.setBuyerVolumeKg(buyerVolume);
        response.setMandiVolumeKg(mandiVolume);
        response.setBuyerCapacityKg(buyerCapacity);

        response.setDistanceToMandiKm(distToMandi);
        response.setDistanceToBuyerKm(Math.round(distToBuyer * 10.0) / 10.0);

        response.setMandiModalPricePerKg(benchmarkMandiPrice);
        response.setMandiGrossRevenue(mandiGross);
        response.setMandiTransportCost(mandiTransport);
        response.setMandiApmcCessAndCommission(mandiCess);
        response.setMandiNetEarnings(mandiNet);

        response.setDirectAgreedPricePerKg(directPrice);
        response.setBuyerPortionGrossRevenue(buyerPortionGross);
        response.setMandiPortionGrossRevenue(mandiPortionGross);
        response.setHybridTotalGrossRevenue(hybridTotalGross);
        response.setHybridTransportCost(hybridTransport);
        response.setHybridMandiCess(hybridMandiCess);
        response.setHybridNetEarnings(hybridNet);

        response.setNetFarmerAdvantage(netFarmerAdvantage);
        response.setDirectDealBetter(isDirectDealBetter);
        response.setGrossRevenueBoost(grossBoost);
        response.setCommissionSavings(cessSavings);

        String summary = String.format(
                "By selling a partial volume of %.0f kg to %s @ ₹%s/kg and delivering the remaining %.0f kg to APMC Mandi @ ₹%s/kg, your total take-home net profit increases by +₹%s (+%.1f%%) over selling the entire lot at the mandi auction. This is driven by a +₹%s revenue boost and ₹%s saved in legally exempt APMC cess.",
                buyerVolume,
                buyer.getName(),
                directPrice.toPlainString(),
                mandiVolume,
                benchmarkMandiPrice.toPlainString(),
                netFarmerAdvantage.toPlainString(),
                mandiNet.compareTo(BigDecimal.ZERO) > 0 ? netFarmerAdvantage.divide(mandiNet, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0,
                grossBoost.toPlainString(),
                cessSavings.toPlainString()
        );
        response.setAuditSummary(summary);

        return response;
    }

    /**
     * Returns distinct filter options.
     */
    public BuyerFilterOptionsDto getFilterOptions() {
        List<String> districts = buyerRepository.findDistinctDistricts();
        List<String> types = buyerRepository.findDistinctBuyerTypes();
        List<String> corridors = buyerRepository.findDistinctHighwayCorridors();
        List<String> commodities = commodityRepository.findByIsActiveTrueOrderByNameAsc().stream()
                .map(Commodity::getName)
                .collect(Collectors.toList());

        return new BuyerFilterOptionsDto(districts, types, corridors, commodities);
    }

    // Helper methods
    private BuyerDto mapToDto(Buyer b, BigDecimal benchmarkPrice) {
        BuyerDto dto = new BuyerDto();
        dto.setId(b.getId());
        dto.setName(b.getName());
        dto.setBuyerType(b.getBuyerType());
        dto.setContactPerson(b.getContactPerson());
        dto.setPhoneNumber(b.getPhoneNumber());
        dto.setEmail(b.getEmail());
        dto.setAddress(b.getAddress());
        dto.setDistrict(b.getDistrict());
        dto.setState(b.getState());
        dto.setHighwayCorridor(b.getHighwayCorridor());
        dto.setWaypointLandmark(b.getWaypointLandmark());
        dto.setLatitude(b.getLatitude());
        dto.setLongitude(b.getLongitude());
        dto.setVerificationStatus(b.getVerificationStatus());
        dto.setVerificationBadgeReason(b.getVerificationBadgeReason());
        dto.setOperatingHours(b.getOperatingHours());

        List<BuyerCommodityDto> commDtos = b.getBuyerCommodities().stream().map(bc -> {
            BigDecimal bench = resolveBenchmarkPrice(bc.getCommodity().getNormalizedName());
            return new BuyerCommodityDto(
                    bc.getCommodity().getName(),
                    bc.getCommodity().getNormalizedName(),
                    bc.getBuyingCapacityKg(),
                    bc.getQuotedPricePerKg(),
                    bench,
                    bc.getRetailMarketPricePerKg(),
                    bc.getMinGradeAccepted()
            );
        }).collect(Collectors.toList());

        dto.setCommodities(commDtos);
        return dto;
    }

    private BigDecimal resolveBenchmarkPrice(String normalizedName) {
        if (normalizedName == null) return new BigDecimal("22.00");
        return DEFAULT_MANDI_BENCHMARKS.getOrDefault(normalizedName.toLowerCase(), new BigDecimal("25.00"));
    }

    private boolean isGradeCompatible(String cropGrade, String minGradeAccepted) {
        if (cropGrade == null || minGradeAccepted == null) return true;
        int cropRank = gradeRank(cropGrade);
        int buyerReqRank = gradeRank(minGradeAccepted);
        return cropRank >= buyerReqRank;
    }

    private int gradeRank(String grade) {
        String g = grade.toUpperCase();
        if (g.contains("A")) return 3;
        if (g.contains("B")) return 2;
        if (g.contains("C")) return 1;
        return 2;
    }
}
