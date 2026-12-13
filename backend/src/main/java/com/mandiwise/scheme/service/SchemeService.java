package com.mandiwise.scheme.service;

import com.mandiwise.common.exception.ResourceNotFoundException;
import com.mandiwise.entity.Farm;
import com.mandiwise.entity.FarmerProfile;
import com.mandiwise.entity.User;
import com.mandiwise.recommendation.model.DistrictLocation;
import com.mandiwise.repository.FarmRepository;
import com.mandiwise.repository.FarmerProfileRepository;
import com.mandiwise.repository.UserRepository;
import com.mandiwise.scheme.dto.*;
import com.mandiwise.scheme.entity.GovernmentScheme;
import com.mandiwise.scheme.repository.GovernmentSchemeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SchemeService {

    public static final String ADVISORY_DISCLAIMER =
            "MandiWise indicates potential eligibility from published criteria; official eligibility and approval rest solely with the administering department.";

    private static final int STALENESS_DAYS = 180;
    private static final BigDecimal HECTARES_TO_ACRES = new BigDecimal("2.471");
    private static final BigDecimal GUNTAS_PER_ACRE = new BigDecimal("40");

    private final GovernmentSchemeRepository schemeRepository;
    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final FarmRepository farmRepository;

    public SchemeService(
            GovernmentSchemeRepository schemeRepository,
            UserRepository userRepository,
            FarmerProfileRepository farmerProfileRepository,
            FarmRepository farmRepository) {
        this.schemeRepository = schemeRepository;
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.farmRepository = farmRepository;
    }

    public List<SchemeDto> getSchemes(
            String level,
            String category,
            String status,
            String search,
            boolean includeOutdated,
            boolean potentiallyEligibleOnly,
            SchemeContextParams context) {

        SchemeContextParams ctx = context != null ? context : new SchemeContextParams();
        List<GovernmentScheme> allActive = schemeRepository.findByIsActiveTrueOrderByNameAsc();

        List<SchemeDto> evaluated = new ArrayList<>();
        for (GovernmentScheme s : allActive) {
            if (isNonBlank(level) && !level.trim().equalsIgnoreCase(s.getLevel())) continue;
            if (isNonBlank(category) && !category.trim().equalsIgnoreCase(s.getCategory())) continue;
            if (isNonBlank(status) && !status.trim().equalsIgnoreCase(s.getSchemeStatus())) continue;
            if (isNonBlank(search)) {
                String q = search.trim().toLowerCase();
                boolean hits = s.getName().toLowerCase().contains(q)
                        || s.getShortSummary().toLowerCase().contains(q)
                        || s.getAdministeringDepartment().toLowerCase().contains(q)
                        || s.getBenefitsSummary().toLowerCase().contains(q);
                if (!hits) continue;
            }

            SchemeDto dto = new SchemeDto();
            populateSummaryAndEvaluate(s, dto, ctx);

            if (!includeOutdated && dto.isOutdated()) continue;
            if (potentiallyEligibleOnly && !"POTENTIALLY_ELIGIBLE".equals(dto.getEligibilityMatch())) continue;

            evaluated.add(dto);
        }

        // Rank POTENTIALLY_ELIGIBLE first, then PARTIAL/INSUFFICIENT, then NOT_MATCHING
        evaluated.sort(Comparator.comparingInt(dto -> rankMatch(dto.getEligibilityMatch())));
        return evaluated;
    }

    public SchemeDetailDto getSchemeById(UUID id, SchemeContextParams context) {
        GovernmentScheme scheme = schemeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Government scheme not found with id: " + id));

        SchemeContextParams ctx = context != null ? context : new SchemeContextParams();
        SchemeDetailDto detail = new SchemeDetailDto();
        populateSummaryAndEvaluate(scheme, detail, ctx);

        detail.setDescription(scheme.getDescription());
        detail.setRequiredDocuments(splitSemiColon(scheme.getRequiredDocuments()));
        detail.setApplicationSteps(splitSemiColon(scheme.getApplicationSteps()));
        detail.setMaxLandAreaAcres(scheme.getMaxLandAreaAcres());
        detail.setMinLandAreaAcres(scheme.getMinLandAreaAcres());
        detail.setEligibleFarmerCategories(scheme.getEligibleFarmerCategories());
        detail.setEligibleIrrigationTypes(scheme.getEligibleIrrigationTypes());
        detail.setApplicableSeasons(scheme.getApplicableSeasons());
        detail.setTargetDistricts(scheme.getTargetDistricts());
        detail.setTargetCrops(scheme.getTargetCrops());
        return detail;
    }

    public FarmerContextSnapshotDto getProfileContext(String emailOrNull) {
        if (!isNonBlank(emailOrNull)) {
            return new FarmerContextSnapshotDto(false, null, null, null, null);
        }

        Optional<User> userOpt = userRepository.findByEmail(emailOrNull.trim().toLowerCase(Locale.ROOT));
        if (userOpt.isEmpty()) {
            return new FarmerContextSnapshotDto(false, null, null, null, null);
        }

        Optional<FarmerProfile> profileOpt = farmerProfileRepository.findByUserId(userOpt.get().getId());
        if (profileOpt.isEmpty()) {
            return new FarmerContextSnapshotDto(false, null, null, null, null);
        }

        FarmerProfile profile = profileOpt.get();
        List<Farm> farms = farmRepository.findByFarmerProfileIdOrderByCreatedAtAsc(profile.getId());

        String district = profile.getDistrict();
        String taluk = profile.getTaluk();
        BigDecimal totalAcres = BigDecimal.ZERO;

        if (!farms.isEmpty()) {
            Farm primary = farms.get(0);
            if (isNonBlank(primary.getDistrict())) {
                district = primary.getDistrict();
            }
            if (isNonBlank(primary.getTaluk())) {
                taluk = primary.getTaluk();
            }
            for (Farm f : farms) {
                BigDecimal converted = convertToAcres(f.getLandArea(), f.getLandAreaUnit());
                if (converted != null) {
                    totalAcres = totalAcres.add(converted);
                }
            }
        }

        BigDecimal resolvedAcres = totalAcres.compareTo(BigDecimal.ZERO) > 0
                ? totalAcres.setScale(2, RoundingMode.HALF_UP)
                : null;
        boolean hasData = isNonBlank(district) || resolvedAcres != null;
        return new FarmerContextSnapshotDto(hasData, district, taluk, resolvedAcres, profile.getPreferredLanguage());
    }

    public SchemeFilterOptionsDto getFilterOptions() {
        List<String> districts = DistrictLocation.getAllDistricts().stream()
                .map(DistrictLocation::getDistrictName)
                .collect(Collectors.toList());

        return new SchemeFilterOptionsDto(
                schemeRepository.findDistinctLevels(),
                schemeRepository.findDistinctCategories(),
                List.of("ACTIVE", "UNDER_REVIEW", "INACTIVE", "UNKNOWN"),
                districts,
                List.of("Tomato", "Onion", "Potato", "Green Chilli", "Brinjal"),
                List.of("RED_LOAM", "BLACK_COTTON", "LATERITE", "ALLUVIAL"),
                List.of("RAINFED", "DRIP", "BOREWELL", "CANAL"),
                List.of("SMALL_MARGINAL", "MEDIUM_LARGE", "TENANT", "FPO_MEMBER"),
                List.of("KHARIF", "RABI", "ZAID")
        );
    }

    private void populateSummaryAndEvaluate(GovernmentScheme s, SchemeDto dto, SchemeContextParams ctx) {
        dto.setId(s.getId());
        dto.setSlug(s.getSlug());
        dto.setName(s.getName());
        dto.setShortSummary(s.getShortSummary());
        dto.setCategory(s.getCategory());
        dto.setAdministeringDepartment(s.getAdministeringDepartment());
        dto.setLevel(s.getLevel());
        dto.setState(s.getState());
        dto.setBenefitsSummary(s.getBenefitsSummary());
        dto.setEligibilitySummary(s.getEligibilitySummary());
        dto.setOfficialSourceLabel(s.getOfficialSourceLabel());
        dto.setApplicationUrl(s.getApplicationUrl());
        dto.setLastVerifiedAt(s.getLastVerifiedAt());
        dto.setDeadlineText(s.getDeadlineText());
        dto.setSchemeStatus(s.getSchemeStatus());
        dto.setAdvisoryDisclaimer(ADVISORY_DISCLAIMER);
        dto.setAdditionalConditionsToVerify(splitSemiColon(s.getAdditionalConditionsText()));

        boolean statusNotActive = !"ACTIVE".equalsIgnoreCase(s.getSchemeStatus());
        boolean verifiedStale = s.getLastVerifiedAt() != null
                && s.getLastVerifiedAt().isBefore(OffsetDateTime.now().minusDays(STALENESS_DAYS));
        boolean outdated = statusNotActive || verifiedStale;
        dto.setOutdated(outdated);

        if (statusNotActive) {
            dto.setVerificationNotice("Scheme status is " + s.getSchemeStatus()
                    + ". Confirm active circular guidelines on the official portal before applying.");
        } else if (verifiedStale) {
            dto.setVerificationNotice("Last verified over 180 days ago. Verify latest terms on the official portal.");
        }

        evaluateRules(s, dto, ctx, outdated);
    }

    private void evaluateRules(GovernmentScheme s, SchemeDto dto, SchemeContextParams ctx, boolean outdated) {
        List<String> matchReasons = new ArrayList<>();
        List<String> missingFields = new ArrayList<>();
        List<String> unmetCriteria = new ArrayList<>();

        // 1. Check District
        if (!isWildcard(s.getTargetDistricts())) {
            if (!isNonBlank(ctx.getDistrict())) {
                missingFields.add("District");
            } else if (matchesTag(ctx.getDistrict(), s.getTargetDistricts())) {
                matchReasons.add("Applicable in " + ctx.getDistrict() + " district");
            } else {
                unmetCriteria.add("Restricted to notified districts: " + s.getTargetDistricts());
            }
        } else if (isNonBlank(ctx.getDistrict())) {
            matchReasons.add("Available in " + ctx.getDistrict() + " (" + s.getState() + ")");
        }

        // 2. Check Landholding bounds
        if (s.getMaxLandAreaAcres() != null || s.getMinLandAreaAcres() != null) {
            if (ctx.getLandAreaAcres() == null) {
                missingFields.add("Landholding (Acres)");
            } else {
                boolean tooBig = s.getMaxLandAreaAcres() != null && ctx.getLandAreaAcres().compareTo(s.getMaxLandAreaAcres()) > 0;
                boolean tooSmall = s.getMinLandAreaAcres() != null && ctx.getLandAreaAcres().compareTo(s.getMinLandAreaAcres()) < 0;
                if (tooBig) {
                    unmetCriteria.add("Holding " + ctx.getLandAreaAcres() + " acres exceeds scheme cap of " + s.getMaxLandAreaAcres() + " acres");
                } else if (tooSmall) {
                    unmetCriteria.add("Requires minimum holding/catchment of " + s.getMinLandAreaAcres() + " acres");
                } else {
                    matchReasons.add("Landholding (" + ctx.getLandAreaAcres() + " acres) fits holding limits");
                }
            }
        }

        // 3. Check Farmer Category
        if (!isWildcard(s.getEligibleFarmerCategories())) {
            if (!isNonBlank(ctx.getFarmerCategory())) {
                missingFields.add("Farmer Category");
            } else if (matchesTag(ctx.getFarmerCategory(), s.getEligibleFarmerCategories())) {
                matchReasons.add("Farmer category (" + formatEnumLabel(ctx.getFarmerCategory()) + ") included");
            } else {
                unmetCriteria.add("Targeted toward farmer categories: " + s.getEligibleFarmerCategories());
            }
        }

        // 4. Check Irrigation Type
        if (!isWildcard(s.getEligibleIrrigationTypes())) {
            if (!isNonBlank(ctx.getIrrigationType())) {
                missingFields.add("Irrigation Type");
            } else if (matchesTag(ctx.getIrrigationType(), s.getEligibleIrrigationTypes())) {
                matchReasons.add("Irrigation profile (" + formatEnumLabel(ctx.getIrrigationType()) + ") aligns with scheme");
            } else {
                unmetCriteria.add("Intended for irrigation setup: " + s.getEligibleIrrigationTypes());
            }
        }

        // 5. Check Season
        if (!isWildcard(s.getApplicableSeasons())) {
            if (!isNonBlank(ctx.getSeason())) {
                missingFields.add("Cropping Season");
            } else if (matchesTag(ctx.getSeason(), s.getApplicableSeasons())) {
                matchReasons.add("Active for " + formatEnumLabel(ctx.getSeason()) + " season");
            } else {
                unmetCriteria.add("Applies to seasons: " + s.getApplicableSeasons());
            }
        }

        // 6. Check Crop
        if (!isWildcard(s.getTargetCrops())) {
            if (!isNonBlank(ctx.getCrop())) {
                missingFields.add("Target Crop");
            } else if (matchesTag(ctx.getCrop(), s.getTargetCrops())) {
                matchReasons.add("Supports horticulture/crop: " + ctx.getCrop());
            } else {
                unmetCriteria.add("Covers crops: " + s.getTargetCrops());
            }
        }

        // Non-ACTIVE gate (evaluated regardless of empty guest context)
        if ("INACTIVE".equalsIgnoreCase(s.getSchemeStatus())) {
            dto.setMatchReasons(matchReasons);
            dto.setMissingContextFields(missingFields);
            dto.setUnmetCriteria(unmetCriteria);
            dto.setEligibilityMatch("NOT_MATCHING_CRITERIA");
            return;
        }

        // Handle completely empty context cleanly
        if (ctx.isAllEmpty()) {
            if (missingFields.isEmpty()) {
                missingFields.add("District or Farm Context");
            }
            dto.setMatchReasons(matchReasons);
            dto.setMissingContextFields(missingFields);
            dto.setUnmetCriteria(unmetCriteria);
            dto.setEligibilityMatch("INSUFFICIENT_CONTEXT");
            return;
        }

        dto.setMatchReasons(matchReasons);
        dto.setMissingContextFields(missingFields);
        dto.setUnmetCriteria(unmetCriteria);

        if (outdated) {
            dto.setEligibilityMatch(unmetCriteria.isEmpty() ? "PARTIAL_MATCH_CHECK_CRITERIA" : "NOT_MATCHING_CRITERIA");
            return;
        }

        if (!unmetCriteria.isEmpty()) {
            dto.setEligibilityMatch("NOT_MATCHING_CRITERIA");
        } else if (!missingFields.isEmpty()) {
            dto.setEligibilityMatch(matchReasons.isEmpty() ? "INSUFFICIENT_CONTEXT" : "PARTIAL_MATCH_CHECK_CRITERIA");
        } else if (!isNonBlank(ctx.getDistrict()) && !isNonBlank(ctx.getFarmerCategory()) && ctx.getLandAreaAcres() == null) {
            missingFields.add("District or Farmer Category");
            dto.setEligibilityMatch("INSUFFICIENT_CONTEXT");
        } else {
            dto.setEligibilityMatch("POTENTIALLY_ELIGIBLE");
        }
    }

    private BigDecimal convertToAcres(BigDecimal rawArea, String unit) {
        if (rawArea == null) return null;
        if ("HECTARES".equalsIgnoreCase(unit)) {
            return rawArea.multiply(HECTARES_TO_ACRES).setScale(2, RoundingMode.HALF_UP);
        }
        if ("GUNTAS".equalsIgnoreCase(unit)) {
            return rawArea.divide(GUNTAS_PER_ACRE, 2, RoundingMode.HALF_UP);
        }
        return rawArea.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isWildcard(String value) {
        return value == null || value.isBlank() || "ALL".equalsIgnoreCase(value.trim());
    }

    private boolean matchesTag(String candidate, String csvTargets) {
        String norm = candidate.trim().toLowerCase();
        for (String token : csvTargets.split(",")) {
            if (token.trim().toLowerCase().equals(norm)) {
                return true;
            }
        }
        return false;
    }

    private List<String> splitSemiColon(String raw) {
        if (!isNonBlank(raw)) return List.of();
        return Arrays.stream(raw.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String formatEnumLabel(String enumVal) {
        return enumVal.replace('_', ' ');
    }

    private boolean isNonBlank(String val) {
        return val != null && !val.isBlank();
    }

    private int rankMatch(String match) {
        if ("POTENTIALLY_ELIGIBLE".equals(match)) return 0;
        if ("PARTIAL_MATCH_CHECK_CRITERIA".equals(match)) return 1;
        if ("INSUFFICIENT_CONTEXT".equals(match)) return 2;
        return 3;
    }
}
