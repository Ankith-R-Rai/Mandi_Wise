package com.mandiwise.scheme.service;

import com.mandiwise.insight.entity.AgriculturalInsight;
import com.mandiwise.insight.entity.CropRotationRule;
import com.mandiwise.insight.entity.InsightCommodity;
import com.mandiwise.insight.repository.AgriculturalInsightRepository;
import com.mandiwise.insight.repository.CropRotationRuleRepository;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.entity.DataSource;
import com.mandiwise.market.repository.CommodityRepository;
import com.mandiwise.market.repository.DataSourceRepository;
import com.mandiwise.scheme.entity.GovernmentScheme;
import com.mandiwise.scheme.repository.GovernmentSchemeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SchemeInsightDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(SchemeInsightDataSeeder.class);

    // Verified baseline verification timestamp (current official guidelines check)
    private static final OffsetDateTime VERIFIED_DATE = OffsetDateTime.of(2026, 11, 25, 10, 0, 0, 0, ZoneOffset.UTC);

    private final DataSourceRepository dataSourceRepository;
    private final CommodityRepository commodityRepository;
    private final GovernmentSchemeRepository schemeRepository;
    private final AgriculturalInsightRepository insightRepository;
    private final CropRotationRuleRepository rotationRuleRepository;

    public SchemeInsightDataSeeder(
            DataSourceRepository dataSourceRepository,
            CommodityRepository commodityRepository,
            GovernmentSchemeRepository schemeRepository,
            AgriculturalInsightRepository insightRepository,
            CropRotationRuleRepository rotationRuleRepository) {
        this.dataSourceRepository = dataSourceRepository;
        this.commodityRepository = commodityRepository;
        this.schemeRepository = schemeRepository;
        this.insightRepository = insightRepository;
        this.rotationRuleRepository = rotationRuleRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @org.springframework.core.annotation.Order(3)
    @Transactional
    public void onApplicationReady() {
        seedAll();
    }

    @Transactional
    public void seedAll() {
        Map<String, DataSource> sources = ensureSources();
        Map<String, Commodity> commodities = loadTrackedCommodities();

        seedSchemes(sources);
        seedInsights(sources, commodities);
        seedCropRotationRules();

        log.info("Phase 10 schemes, insights, and crop rotation catalog synchronized (schemes={}, insights={}, rotations={})",
                schemeRepository.count(), insightRepository.count(), rotationRuleRepository.count());
    }

    private Map<String, DataSource> ensureSources() {
        Map<String, DataSource> map = new HashMap<>();
        map.put("pmkisan", getOrCreateSource("PM-KISAN Official Portal", "PORTAL", "https://pmkisan.gov.in"));
        map.put("pmfby", getOrCreateSource("PMFBY Official Portal", "PORTAL", "https://pmfby.gov.in"));
        map.put("raitamitra", getOrCreateSource("Karnataka Raitha Mitra (Dept. of Agriculture)", "PORTAL", "https://raitamitra.karnataka.gov.in"));
        map.put("horticulture", getOrCreateSource("Karnataka Dept. of Horticulture & MIDH", "PORTAL", "https://horticulture.karnataka.gov.in"));
        map.put("myscheme", getOrCreateSource("MyScheme / Govt of India", "PORTAL", "https://www.myscheme.gov.in"));
        map.put("soilhealth", getOrCreateSource("Soil Health Card Portal (MoA&FW)", "PORTAL", "https://soilhealth.dac.gov.in"));
        map.put("mnre", getOrCreateSource("PM-KUSUM (MNRE) & KREDL Karnataka", "PORTAL", "https://pmkusum.mnre.gov.in"));
        map.put("enam", getOrCreateSource("e-NAM (SFAC / MoA&FW)", "PORTAL", "https://www.enam.gov.in"));
        map.put("iihr", getOrCreateSource("ICAR-IIHR & UAS Bengaluru Extension", "RESEARCH", "https://iihr.res.in"));
        map.put("dogr", getOrCreateSource("ICAR-Directorate of Onion & Garlic Research", "RESEARCH", "https://dogr.res.in"));
        map.put("cpri", getOrCreateSource("ICAR-Central Potato Research Institute", "RESEARCH", "https://cpri.icar.gov.in"));
        return map;
    }

    private DataSource getOrCreateSource(String name, String type, String url) {
        return dataSourceRepository.findByName(name)
                .orElseGet(() -> dataSourceRepository.save(new DataSource(name, type, url)));
    }

    private Map<String, Commodity> loadTrackedCommodities() {
        Map<String, Commodity> map = new HashMap<>();
        for (Commodity c : commodityRepository.findAll()) {
            map.put(c.getNormalizedName().toLowerCase(), c);
        }
        return map;
    }

    private void seedSchemes(Map<String, DataSource> sources) {
        upsertScheme(
                "pm-kisan",
                "PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)",
                "Direct annual income support of Rs 6,000 in three equal installments for landholding farmer families.",
                "Central sector scheme administered by the Department of Agriculture & Farmers Welfare to supplement financial needs of cultivable landholding farmer families across India.",
                "INCOME_SUPPORT",
                "Department of Agriculture & Farmers Welfare, Govt. of India",
                "CENTRAL",
                "All India",
                "Landholding farmer families with cultivable agricultural land recorded in their name.",
                "Must satisfy land-record ownership (Karnataka FRUITS/RTC) and exclusion norms (excludes income tax payers, institutional landholders, and constitutional/pension exclusions); Aadhaar e-KYC and bank DBT seeding required.",
                "Rs 6,000 per year transferred via DBT in three equal 4-monthly installments of Rs 2,000.",
                "Aadhaar Card;RTC (Pahani) / Khata land ownership record;Karnataka FRUITS ID;Aadhaar-seeded Bank Passbook",
                "1. Register or verify FRUITS ID with local Revenue/Agriculture office.;2. Complete Aadhaar e-KYC on pmkisan.gov.in or nearest CSC.;3. Ensure bank account has NPCI DBT mapping enabled.",
                "https://pmkisan.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE",
                "ALL", "ALL", "ALL", "ALL",
                sources.get("pmkisan"),
                "PM-KISAN Official Portal (pmkisan.gov.in)",
                "Ongoing / Rolling",
                "ACTIVE"
        );

        upsertScheme(
                "pmfby-karnataka",
                "PMFBY (Pradhan Mantri Fasal Bima Yojana — Karnataka)",
                "Subsidized crop insurance covering non-preventable natural risks from sowing to post-harvest.",
                "Central yield-based and weather-indexed crop insurance implemented in Karnataka for notified crops and revenue circles/gram panchayats against drought, excess rain, hailstorm, and post-harvest losses.",
                "CROP_INSURANCE",
                "Ministry of Agriculture & Farmers Welfare & Dept. of Agriculture, Karnataka",
                "CENTRAL",
                "Karnataka",
                "Landowner farmers, sharecroppers, and tenant farmers cultivating notified crops in notified Karnataka taluks/hoblis.",
                "Crop and taluk/hobli must be notified for the active Kharif or Rabi season under Karnataka Samrakshane portal before enrollment cutoff.",
                "Farmer premium capped at 2% (Kharif), 1.5% (Rabi), and 5% (Commercial/Horticultural crops like Tomato, Onion, Potato, Chilli); balance premium subsidized by Centre and State.",
                "Aadhaar Card;RTC (Pahani) or registered Tenancy Agreement;Sowing Certificate / FRUITS ID;Bank Passbook",
                "1. Check notified crop & cutoff date for your taluk on pmfby.gov.in or Raitha Samparka Kendra.;2. Enroll via bank (mandatory for KCC loanee unless opted out) or CSC/Samrakshane portal.;3. Pay capped farmer share premium before season deadline.",
                "https://pmfby.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,TENANT",
                "ALL", "KHARIF,RABI", "ALL", "ALL",
                sources.get("pmfby"),
                "PMFBY Official Portal (pmfby.gov.in)",
                "Kharif: July 31 | Rabi: Dec 31 (Seasonal)",
                "ACTIVE"
        );

        upsertScheme(
                "krishi-bhagya-karnataka",
                "Karnataka Krishi Bhagya Scheme",
                "80% to 90% subsidy for rainwater harvesting farm ponds (Krishi Honda), polythene lining, and water-lifting units.",
                "Flagship dryland rainwater conservation scheme by the Department of Agriculture, Government of Karnataka, helping rainfed farmers capture monsoon runoff in Krishi Honda farm ponds for critical protective irrigation.",
                "IRRIGATION",
                "Department of Agriculture, Government of Karnataka",
                "STATE",
                "Karnataka",
                "Permanent Karnataka farmers with rainfed agricultural landholding (generally >= 1.0 acre catchment) who have not availed identical farm pond subsidy in the prior 4 years.",
                "Requires site feasibility inspection by taluk agriculture officer; applicant must not have availed a farm pond under Krishi Bhagya/MGNREGA in the preceding 4 years.",
                "Up to 80% subsidy for General category farmers and up to 90% subsidy for SC/ST farmers on Krishi Honda excavation, polythene lining, diesel/lifting pumpset, and micro-irrigation components.",
                "Karnataka FRUITS ID;Current RTC (Pahani);Aadhaar Card;Bank Passbook Copy;Undertaking of no prior 4-year benefit",
                "1. Submit prescribed application at your nearest Raitha Samparka Kendra (RSK).;2. Verification of FRUITS ID and 4-year non-duplication check.;3. Await technical feasibility inspection before beginning excavation.",
                "https://raitamitra.karnataka.gov.in",
                null, new BigDecimal("1.00"),
                "SMALL_MARGINAL,MEDIUM_LARGE",
                "RAINFED,DRIP", "KHARIF,RABI", "ALL", "ALL",
                sources.get("raitamitra"),
                "Karnataka Raitha Mitra (raitamitra.karnataka.gov.in)",
                "Annual District Target Windows via RSK",
                "ACTIVE"
        );

        upsertScheme(
                "pmksy-per-drop-more-crop",
                "PMKSY — Per Drop More Crop (Micro-Irrigation Subsidy)",
                "55% central baseline subsidy, enhanced up to 90% with Karnataka State top-ups for drip and sprinkler irrigation.",
                "Micro-irrigation assistance promoting water-use efficiency in horticulture and row crops through drip and sprinkler installations administered via Karnataka Horticulture (fruits/vegetables) and Agriculture (field crops) departments.",
                "IRRIGATION",
                "MoA&FW & Dept. of Horticulture / Agriculture, Karnataka",
                "CENTRAL",
                "Karnataka",
                "Farmers owning agricultural land with an assured irrigation source (borewell, open well, farm pond) wishing to install drip or sprinkler systems.",
                "Prior departmental approval and valid FRUITS ID are mandatory before purchasing drip/sprinkler hardware from empaneled vendors.",
                "Central baseline subsidy of 55% for Small & Marginal farmers (up to 5 acres / 2 ha) and 45% for other farmers; Karnataka state top-ups increase combined support up to 90% for eligible Small/Marginal beneficiaries.",
                "Karnataka FRUITS ID;RTC (Pahani);Water Source Availability Proof;Aadhaar Card;Vendor Quotation from Empaneled Supplier",
                "1. Apply via Raitha Samparka Kendra (field crops) or District Horticulture Office (vegetables/fruits) with FRUITS ID.;2. Obtain pre-installation work order.;3. Complete installation and GPS verification for DBT subsidy release.",
                "https://raitamitra.karnataka.gov.in",
                new BigDecimal("5.00"), null,
                "SMALL_MARGINAL",
                "DRIP,BOREWELL,CANAL", "ALL", "ALL", "ALL",
                sources.get("raitamitra"),
                "PIB / Karnataka Raitha Mitra (raitamitra.karnataka.gov.in)",
                "Ongoing subject to annual district budget",
                "ACTIVE"
        );

        upsertScheme(
                "raitha-siri-karnataka",
                "Karnataka Raitha Siri Scheme (Minor Millet Incentive)",
                "Rs 10,000 per hectare DBT cash incentive (up to 2 hectares) for cultivating traditional minor millets.",
                "State Department of Agriculture incentive encouraging Karnataka dryland farmers to cultivate nutri-cereals/Siridhanya (Foxtail, Little, Kodo, Barnyard, Browntop, and Proso millets)—an ideal rotation break crop after Solanaceae vegetables.",
                "INCOME_SUPPORT",
                "Department of Agriculture, Government of Karnataka",
                "STATE",
                "Karnataka",
                "Karnataka farmers cultivating minor millets (Siridhanya) recorded in crop survey and linked to FRUITS ID, capped at 2 hectares (~4.94 acres).",
                "Crop cultivation must be verified via Karnataka crop survey (Bele Samikshe) for traditional minor millets (excludes sorghum/maize/ragi unless notified in specific circulars).",
                "Direct Benefit Transfer of Rs 10,000 per hectare (max Rs 20,000 up to 2 hectares) credited directly to farmer's bank account.",
                "Karnataka FRUITS ID;RTC (Pahani);Crop Survey (Bele Samikshe) Entry;Aadhaar-linked Bank Account",
                "1. Register landholding and millet crop under FRUITS & Kharif/Rabi Bele Samikshe.;2. Contact local RSK to confirm minor millet incentive enrollment.;3. Receive DBT upon revenue/agriculture verification.",
                "https://raitamitra.karnataka.gov.in",
                new BigDecimal("4.94"), null,
                "SMALL_MARGINAL,MEDIUM_LARGE",
                "RAINFED", "KHARIF", "ALL", "ALL",
                sources.get("raitamitra"),
                "Karnataka Raitha Mitra (raitamitra.karnataka.gov.in)",
                "Kharif Crop Survey Window",
                "ACTIVE"
        );

        upsertScheme(
                "soil-health-card",
                "Soil Health Card (SHC) Scheme",
                "Free biennial soil testing and crop-wise NPK and micronutrient dosage advisories.",
                "National soil nutrition testing program issuing farm-specific Soil Health Cards every 2 years assessing 12 soil parameters (pH, EC, organic carbon, N, P, K, S, Zn, Fe, Cu, Mn, B) to cut excessive chemical fertilizer expenses.",
                "SOIL_HEALTH",
                "Department of Agriculture & Farmers Welfare, Govt. of India",
                "CENTRAL",
                "All India",
                "All farmers owning or cultivating agricultural land; samples collected at grid/farm level through state soil testing laboratories and RSKs.",
                "Check sample collection schedule at nearest Taluk Soil Testing Laboratory or Raitha Samparka Kendra.",
                "Free soil laboratory analysis every 2 years with customized organic manure and balanced NPK/micronutrient fertilizer schedule tailored to target crops.",
                "Aadhaar Card;Survey Number / RTC Details;Mobile Number for SMS/Portal Download",
                "1. Request soil sampling at your nearest Raitha Samparka Kendra or District Soil Testing Lab.;2. Receive printed card or download digitally using farmer ID at soilhealth.dac.gov.in.",
                "https://soilhealth.dac.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,TENANT,FPO_MEMBER",
                "ALL", "ALL", "ALL", "ALL",
                sources.get("soilhealth"),
                "Soil Health Card Portal (soilhealth.dac.gov.in)",
                "Ongoing / Biennial Cycle",
                "ACTIVE"
        );

        upsertScheme(
                "kisan-credit-card",
                "Kisan Credit Card (KCC) & Modified Interest Subvention",
                "Short-term working capital crop loans with prompt repayment subvention yielding 4% effective interest.",
                "Institutional credit instrument providing timely working capital for seeds, fertilizers, labor, and post-harvest marketing expenses through Commercial Banks, RRBs, and Cooperative Societies.",
                "CREDIT",
                "MoA&FW / NABARD & Participating Banks",
                "CENTRAL",
                "All India",
                "Individual/joint cultivator farmers, tenant farmers, oral lessees, sharecroppers, SHGs, and JLGs.",
                "Loan limit is sanctioned by the bank branch based on Scale of Finance for the crop grown and cultivated area; collateral-free up to RBI notified limit (Rs 1.6 lakh).",
                "Short-term crop loans up to Rs 3 lakh attract 1.5% bank interest subvention plus 3% prompt repayment incentive, bringing effective interest rate down to 4% per annum.",
                "Filled KCC Application Form;Aadhaar & PAN/Voter ID;RTC (Pahani) or Tenancy Lease Proof;Passport Photographs",
                "1. Download KCC form from pmkisan.gov.in or collect at nearest RRB/Co-op/Commercial Bank branch.;2. Submit KYC and cropping/landholding documents.;3. Bank verifies Scale of Finance and issues KCC RuPay debit card.",
                "https://www.myscheme.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,TENANT,FPO_MEMBER",
                "ALL", "ALL", "ALL", "ALL",
                sources.get("myscheme"),
                "MyScheme Govt. of India (myscheme.gov.in)",
                "Ongoing / Rolling",
                "ACTIVE"
        );

        upsertScheme(
                "midh-packhouse-karnataka",
                "MIDH / NHM On-Farm Packhouse & Post-Harvest Assistance",
                "Up to 50% subsidy (capped around Rs 2.00 Lakh) for on-farm sorting, grading, and packhouse units.",
                "Post-harvest infrastructure component under the Mission for Integrated Development of Horticulture (MIDH), implemented by the Department of Horticulture, Karnataka to cut spoilage of perishable crops like Tomato, Onion, Green Chilli, and Brinjal.",
                "HORTICULTURE",
                "Mission for Integrated Development of Horticulture & Dept. of Horticulture, Karnataka",
                "STATE",
                "Karnataka",
                "Individual horticulture farmers, FPOs, SHGs, and cooperatives cultivating perishable horticulture crops in Karnataka.",
                "Prior administrative approval from District Senior/Deputy Director of Horticulture is strictly mandatory before starting construction.",
                "Up to 50% cost subsidy (ceiling ~Rs 2.00 Lakh) for standard 9m x 6m on-farm packhouses; 35% credit-linked back-ended subsidy (up to Rs 17.50 Lakh) in general areas for integrated grading/washing packhouses.",
                "Horticulture Land Record (RTC/Khata);FRUITS ID;Aadhaar Card;Standard Layout Estimate / Bank Term Loan Sanction (for integrated units)",
                "1. Approach District Horticulture Office for physical pre-inspection and administrative sanction.;2. Apply on Karnataka Horticulture / MIDH portal (midh.gov.in).;3. Construct unit per NHB/MIDH technical norms for subsidy release.",
                "https://midh.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,FPO_MEMBER",
                "ALL", "ALL", "ALL", "tomato,onion,potato,green chilli,brinjal",
                sources.get("horticulture"),
                "MIDH Guidelines & Dept. of Horticulture Karnataka (midh.gov.in)",
                "Annual State Action Plan Windows",
                "ACTIVE"
        );

        upsertScheme(
                "pm-kusum-karnataka",
                "PM-KUSUM (Components B & C — Solar Agriculture Pumps)",
                "Central + Karnataka subsidy for standalone off-grid solar pumps and solarization of grid pumps.",
                "Ministry of New and Renewable Energy (MNRE) scheme implemented in Karnataka by KREDL and ESCOMs (BESCOM, HESCOM, CESC, GESCOM, MESCOM) to reduce diesel irrigation costs and provide daytime power.",
                "IRRIGATION",
                "MNRE Govt. of India & KREDL / State ESCOMs, Karnataka",
                "CENTRAL",
                "Karnataka",
                "Farmers, FPOs, or Water User Associations owning cultivable land with a functional water source (borewell/open well/pond).",
                "Component B targets off-grid farms lacking regular grid connections; Component C requires an existing authorized ESCOM agricultural pump connection. Beware unauthorized imitation sites; verify via MNRE/KREDL only.",
                "30% Central Financial Assistance (CFA) combined with Karnataka State subsidy (often reaching 60% to 80% combined support on approved capacities up to 7.5 HP).",
                "RTC (Pahani) matching applicant identity;Aadhaar Card;Functional Water Source Declaration;Existing ESCOM RR Number (for Component C)",
                "1. Register only on official state portals (kredl.karnataka.gov.in / souramitra.com / ESCOM office).;2. Undergo water source and site verification.;3. Deposit beneficiary share after vendor allocation.",
                "https://pmkusum.mnre.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,FPO_MEMBER",
                "BOREWELL,DRIP,RAINFED", "ALL", "ALL", "ALL",
                sources.get("mnre"),
                "MNRE PM-KUSUM Official Portal (pmkusum.mnre.gov.in)",
                "State KREDL Tender Cycles",
                "ACTIVE"
        );

        upsertScheme(
                "enam-market-linkage",
                "e-NAM (National Agriculture Market — Digital Mandi Trading)",
                "Free registration for transparent online bidding, quality assaying, and direct RTGS/UPI APMC payouts.",
                "Pan-India electronic trading platform managed by SFAC networking Karnataka APMC yards so farmers obtain competitive bids from across mandis with quality-linked price realization and digital payment.",
                "MARKET_LINKAGE",
                "Small Farmers Agribusiness Consortium (SFAC), MoA&FW",
                "CENTRAL",
                "All India",
                "All farmers bringing notified agricultural commodities to an e-NAM integrated APMC mandi yard.",
                "Commodity lot must be brought to an e-NAM integrated APMC gate for assaying and digital lot entry.",
                "Zero registration cost; transparent electronic auction bidding, scientific quality assaying for Grade A premiums, and direct RTGS/NEFT/BHIM UPI bank settlement.",
                "Aadhaar or Govt Photo ID;Bank Account Number & IFSC;Mobile Number",
                "1. Register free at enam.gov.in, via the e-NAM Mobile App, or at the APMC mandi entry gate.;2. Obtain lot ID and quality assay certificate at mandi.;3. Approve winning electronic bid for direct bank payout.",
                "https://www.enam.gov.in",
                null, null,
                "SMALL_MARGINAL,MEDIUM_LARGE,TENANT,FPO_MEMBER",
                "ALL", "ALL", "ALL", "tomato,onion,potato,green chilli,brinjal",
                sources.get("enam"),
                "e-NAM Official Portal (enam.gov.in)",
                "Ongoing / Always Open",
                "ACTIVE"
        );
    }

    private void upsertScheme(
            String slug, String name, String shortSummary, String description,
            String category, String dept, String level, String state,
            String eligibilitySummary, String additionalConditions, String benefitsSummary,
            String requiredDocs, String appSteps, String appUrl,
            BigDecimal maxAcres, BigDecimal minAcres,
            String farmerCats, String irrTypes, String seasons, String districts, String crops,
            DataSource source, String sourceLabel, String deadline, String status) {

        GovernmentScheme scheme = schemeRepository.findBySlug(slug).orElseGet(GovernmentScheme::new);
        scheme.setSlug(slug);
        scheme.setName(name);
        scheme.setShortSummary(shortSummary);
        scheme.setDescription(description);
        scheme.setCategory(category);
        scheme.setAdministeringDepartment(dept);
        scheme.setLevel(level);
        scheme.setState(state);
        scheme.setEligibilitySummary(eligibilitySummary);
        scheme.setAdditionalConditionsText(additionalConditions);
        scheme.setBenefitsSummary(benefitsSummary);
        scheme.setRequiredDocuments(requiredDocs);
        scheme.setApplicationSteps(appSteps);
        scheme.setApplicationUrl(appUrl);
        scheme.setMaxLandAreaAcres(maxAcres);
        scheme.setMinLandAreaAcres(minAcres);
        scheme.setEligibleFarmerCategories(farmerCats);
        scheme.setEligibleIrrigationTypes(irrTypes);
        scheme.setApplicableSeasons(seasons);
        scheme.setTargetDistricts(districts);
        scheme.setTargetCrops(crops);
        scheme.setSource(source);
        scheme.setOfficialSourceLabel(sourceLabel);
        scheme.setLastVerifiedAt(VERIFIED_DATE);
        scheme.setDeadlineText(deadline);
        scheme.setSchemeStatus(status);
        scheme.setActive(true);
        schemeRepository.save(scheme);
    }

    private void seedInsights(Map<String, DataSource> sources, Map<String, Commodity> commodities) {
        upsertInsight(
                "iihr-tomato-bacterial-wilt-idm",
                "Managing Bacterial Wilt (Ralstonia solanacearum) in Karnataka Tomatoes",
                "PEST_DISEASE",
                "Use ICAR-IIHR resistant hybrids/grafting, Pseudomonas fluorescens root dips, and 2-3 year non-solanaceous rotations.",
                "Bacterial wilt survives deep in warm, waterlogged soils and attacks Tomato, Brinjal, Potato, and Green Chilli indiscriminately. Chemical sprays rarely cure vascular wilting once established. ICAR-IIHR (Hessaraghatta, Bengaluru) recommends: (1) Planting resistant varieties/hybrids like Arka Abha or Arka Alok, or seedlings grafted onto wild resistant Solanum rootstocks; (2) Applying Pseudomonas fluorescens / Trichoderma viride enriched FYM at planting; (3) Raising beds for drainage; and (4) Breaking continuous Solanaceae cropping with Finger Millet (Ragi), Maize, or Cowpea.",
                "Kolar",
                "RED_LOAM,LATERITE",
                "KHARIF,RABI",
                sources.get("iihr"),
                "ICAR-IIHR Bengaluru & UAS Bengaluru IDM Guidelines (iihr.res.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"tomato", "brinjal"}
        );

        upsertInsight(
                "iihr-tomato-postharvest-sorting",
                "Field Cooling & Crate Grading to Preserve Tomato Grade A Quality",
                "POST_HARVEST",
                "Harvest at breaker/turning stage in morning hours, shade-cool immediately, and pack in ventilated plastic crates.",
                "Physical bruising and sun-heat buildup during transit account for heavy downgrades from Grade A to Grade C at terminal APMCs. Move harvested tomatoes under field shade within 30 minutes, remove cracked or blossom-end-rot fruits before loading, and avoid stacking over-filled gunny sacks. Eligible FPOs and growers can apply for up to 50% assistance on on-farm packhouses under MIDH guidelines.",
                null,
                "ALL",
                "ALL",
                sources.get("iihr"),
                "ICAR-IIHR Post-Harvest & MIDH Extension Advisory",
                "EDUCATIONAL_GENERAL",
                commodities,
                new String[]{"tomato"}
        );

        upsertInsight(
                "dogr-onion-purple-blotch-dharwad",
                "Purple Blotch (Alternaria porri) Prevention in Dharwad & Gadag Onions",
                "PEST_DISEASE",
                "Adopt wider spacing, moderate nitrogen, Bhima series varieties, and preventive 30-60 DAT spray windows.",
                "Surveys across Dharwad and Gadag Kharif/Late-Kharif onion tracts report severe Purple Blotch pressure during humid spells. ICAR-DOGR recommends: (1) Selecting tolerant cultivars suited to Karnataka such as Bhima Super or Bhima Raj; (2) Treating seed with Trichoderma spp. and avoiding excessive nitrogen fertilization that creates dense, humid canopies; (3) Executing preventative sprays during the 30-60 Days After Transplanting window per local RSK/DOGR guidance; and (4) Rotating away from onion/garlic for up to 3 seasons.",
                "Dharwad",
                "BLACK_COTTON,RED_LOAM",
                "KHARIF,RABI",
                sources.get("dogr"),
                "ICAR-Directorate of Onion & Garlic Research (dogr.res.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"onion"}
        );

        upsertInsight(
                "dogr-onion-curing-storage",
                "Field Windrow Curing & Ventilated Wire-Mesh Storage for Onions",
                "POST_HARVEST",
                "Harvest at 50% neck-fall, field-cure 3-5 days in shaded windrows, then shade-cure 7-10 days before storing.",
                "Improperly cured onion necks invite black mold (Aspergillus niger) and bacterial soft rot in storage, forcing distress sales right at harvest. ICAR-DOGR guidelines advise harvesting when 50% of tops fall over, curing in windrows for 3-5 days (leaves shading the next row's bulbs against sunscald), followed by 7-10 days under ventilated shade until necks pinch tight and outer skins rustle. Store graded bulbs (3-4 ft max depth) in double-walled wire-mesh ventilated structures.",
                null,
                "ALL",
                "RABI,ZAID",
                sources.get("dogr"),
                "ICAR-DOGR Onion Curing & Storage Manual (dogr.res.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"onion"}
        );

        upsertInsight(
                "cpri-potato-late-blight-hassan",
                "Late Blight (Phytophthora infestans) Management in Hassan & Kolar Potatoes",
                "PEST_DISEASE",
                "Shift from susceptible tubers to Kufri Himalini/Girdhari/Abhedya, inspect certified seed, and apply pre-canopy sprays.",
                "Aggressive Late Blight strains thrive when relative humidity exceeds 80% with cool temperatures (10-20 C) in rainfed Hassan Kharif crops and irrigated Kolar/Chikkaballapur Rabi crops. ICAR-CPRI recommends: (1) Replacing susceptible older stocks with certified disease-free seeds of tolerant varieties like Kufri Himalini, Kufri Girdhari, Kufri Surya, or Kufri Abhedya; (2) Applying prophylactic contact sprays (e.g., Mancozeb 75% WP @ 0.2%) at canopy closure before lesions appear; (3) Cutting haulms 2-3 weeks prior to digging in high-blight fields to protect underground tubers; and (4) Never rotating Potato immediately after Tomato, Brinjal, or Chilli.",
                "Hassan",
                "RED_LOAM,LATERITE",
                "KHARIF,RABI",
                sources.get("cpri"),
                "ICAR-Central Potato Research Institute (cpri.icar.gov.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"potato"}
        );

        upsertInsight(
                "uas-chilli-black-thrips-ipm",
                "Integrated Management of Invasive Black Thrips (Thrips parvispinus) in Green Chilli",
                "PEST_DISEASE",
                "Use blue/yellow sticky traps for early detection, eliminate weed hosts, and prioritize Beauveria/neem bio-agents.",
                "Black thrips outbreaks (locally causing severe flower drop and leaf curling / Tamara Roga) require early monitoring before crossing economic threshold levels. UAS Bengaluru and ICAR-IIHR IPM recommendations include: (1) Installing blue and yellow sticky traps right after transplanting; (2) Deep summer ploughing and removing alternate weed hosts along field bunds; (3) Avoiding consecutive chilli/capsicum monoculture; and (4) Using entomopathogenic fungi (Beauveria bassiana / Metarhizium anisopliae) and neem-based botanicals (azadirachtin) to conserve natural predators before threshold-triggered targeted sprays.",
                null,
                "BLACK_COTTON,RED_LOAM",
                "KHARIF,RABI",
                sources.get("iihr"),
                "UAS Bengaluru & ICAR-IIHR Chilli IPM Advisory (uasbangalore.edu.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"green chilli"}
        );

        upsertInsight(
                "iihr-brinjal-shoot-fruit-borer",
                "Brinjal Shoot & Fruit Borer (Leucinodes orbonalis) Mechanical + Pheromone Control",
                "PEST_DISEASE",
                "Clip drooping infested shoots early, install 4-6 Lucin pheromone traps/acre, and integrate Trichogramma & NSKE 5%.",
                "Brinjal shoot and fruit borer is largely host-specific to Solanaceae crops and causes both vegetative dead-hearts and bored, unmarketable fruit. ICAR-IIHR and UAS Bengaluru recommend: (1) Clipping and burying/destroying drooping shoots weekly during vegetative growth; (2) Installing 4-6 Lucin lure sex pheromone traps per acre for early moth trapping; (3) Releasing Trichogramma chilonis egg parasitoids or spraying Bt / 5% Neem Seed Kernel Extract (NSKE); and (4) Strictly rotating brinjal plots with cereals or legumes.",
                null,
                "ALL",
                "ALL",
                sources.get("iihr"),
                "ICAR-IIHR & UAS Bengaluru Vegetable IPM Package",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"brinjal"}
        );

        upsertInsight(
                "raitamitra-soil-drip-efficiency",
                "Balancing Basal NPK with Soil Health Card & Drip Fertigation",
                "SOIL_HEALTH",
                "Calibrate fertilizer splits using biennial Soil Health Card diagnostics to prevent micronutrient lockup and salinity.",
                "Blanket urea or DAP applications without testing often worsen soil pH drift and calcium/boron deficiencies (causing blossom-end rot in Tomatoes and hollow-heart in Potatoes). Pair biennial Soil Health Card reports with split water-soluble nutrients under PMKSY drip lines and FYM/vermicompost enrichment to improve marketable Grade A share while trimming input expenditure.",
                null,
                "ALL",
                "ALL",
                sources.get("soilhealth"),
                "Soil Health Card & Karnataka Dept. of Agriculture (soilhealth.dac.gov.in)",
                "EDUCATIONAL_GENERAL",
                commodities,
                new String[]{"tomato", "potato", "onion", "green chilli", "brinjal"}
        );

        upsertInsight(
                "enam-assaying-quality-realization",
                "Leveraging APMC Quality Assaying & e-NAM Digital Lot Settlement",
                "MARKET_READINESS",
                "Sort and moisture-cure lots before mandi gate entry so scientific quality assaying captures higher online bids.",
                "At e-NAM integrated Karnataka APMCs, produce undergoes standardized moisture, size, and foreign-matter grading at the gate before online pan-state buyer bidding opens. Presenting uniform, clean, pre-sorted lots improves assay scores, attracts out-of-district traders, and enables faster RTGS/UPI payouts directly into your bank account without intermediary fee disputes.",
                null,
                "ALL",
                "ALL",
                sources.get("enam"),
                "e-NAM Farmer Guidance (enam.gov.in)",
                "OFFICIAL_EXTENSION",
                commodities,
                new String[]{"tomato", "onion", "potato", "green chilli", "brinjal"}
        );
    }

    private void upsertInsight(
            String slug, String title, String category, String summary, String content,
            String district, String soilTypes, String seasons,
            DataSource source, String sourceLabel, String reliabilityTier,
            Map<String, Commodity> trackedCommodities, String[] cropTags) {

        AgriculturalInsight insight = insightRepository.findBySlug(slug).orElseGet(AgriculturalInsight::new);
        insight.setSlug(slug);
        insight.setTitle(title);
        insight.setCategory(category);
        insight.setSummary(summary);
        insight.setContent(content);
        insight.setDistrict(district);
        insight.setApplicableSoilTypes(soilTypes);
        insight.setApplicableSeasons(seasons);
        insight.setSource(source);
        insight.setSourceLabel(sourceLabel);
        insight.setReliabilityTier(reliabilityTier);
        insight.setLastVerifiedAt(VERIFIED_DATE);
        insight.setPublicationStatus("PUBLISHED");

        Set<String> desiredTags = new LinkedHashSet<>();
        for (String tag : cropTags) {
            desiredTags.add(tag.toLowerCase().trim());
        }
        insight.getInsightCommodities().removeIf(ic -> !desiredTags.contains(ic.getCommodityNormalizedName()));
        for (InsightCommodity existing : insight.getInsightCommodities()) {
            if (existing.getCommodity() == null) {
                Commodity linked = trackedCommodities.get(existing.getCommodityNormalizedName());
                if (linked != null) {
                    existing.setCommodity(linked);
                }
            }
        }
        Set<String> existingTags = insight.getInsightCommodities().stream()
                .map(InsightCommodity::getCommodityNormalizedName)
                .collect(Collectors.toSet());
        for (String norm : desiredTags) {
            if (!existingTags.contains(norm)) {
                Commodity linked = trackedCommodities.get(norm);
                String display = capitalizeWords(norm);
                insight.addCommodityTag(new InsightCommodity(linked, norm, display));
            }
        }

        insightRepository.save(insight);
    }

    private void seedCropRotationRules() {
        upsertRotation(
                "tomato-to-ragi",
                "tomato", "Solanaceae",
                "Finger Millet (Ragi)", "Poaceae (Cereal/Millet)",
                "RED_LOAM,LATERITE,ALLUVIAL", "KHARIF,RABI", "RAINFED,BOREWELL,CANAL",
                1,
                "Non-host grass family crop that interrupts soil-borne Ralstonia solanacearum (Bacterial Wilt) and root-knot nematode buildup after Tomato.",
                "Fibrous millet roots scavenge deep residual potassium/phosphorus, rebuild organic tilth, and minimize moisture-stress wilt carryover.",
                "Not a guaranteed profit boost on its own; check local Ragi procurement/MSP norms and avoid sowing into waterlogged low-lying patches.",
                "ICAR-IIHR & UAS Bengaluru Package of Practices (iihr.res.in)"
        );

        upsertRotation(
                "tomato-to-cowpea",
                "tomato", "Solanaceae",
                "Cowpea / French Bean", "Fabaceae (Legume)",
                "RED_LOAM,BLACK_COTTON,LATERITE,ALLUVIAL", "KHARIF,RABI,ZAID", "DRIP,BOREWELL,RAINFED",
                2,
                "Short-duration legume breaks continuous Solanaceae pathogen cycles while biologically fixing atmospheric nitrogen in depleted tomato beds.",
                "Improves topsoil nitrogen reserves and supports beneficial rhizosphere microbes when crop residue is incorporated post-harvest.",
                "Verify soil drainage before monsoon sowing and monitor pod borers; legume performance still depends on balanced phosphorus & rhizobium status.",
                "ICAR-IIHR Bengaluru Vegetable Rotation Advisory (iihr.res.in)"
        );

        upsertRotation(
                "tomato-to-onion",
                "tomato", "Solanaceae",
                "Onion", "Amaryllidaceae (Allium)",
                "RED_LOAM,BLACK_COTTON,ALLUVIAL", "RABI,KHARIF", "DRIP,BOREWELL",
                3,
                "Allium roots do not host solanaceous bacterial wilt strains or tomato fruit borers, creating an effective high-value vegetable break.",
                "Shallow fibrous bulb rooting utilizes upper soil moisture cleanly without competing at deep taproot disease zones.",
                "Requires well-drained friable soil and careful pre-monsoon curing management; avoid if root-knot nematode load is already severe without bio-control.",
                "ICAR-IIHR / ICAR-DOGR Cropping Systems Research"
        );

        upsertRotation(
                "potato-to-maize",
                "potato", "Solanaceae",
                "Maize (Makka)", "Poaceae (Cereal)",
                "RED_LOAM,BLACK_COTTON,ALLUVIAL", "KHARIF,RABI", "RAINFED,BOREWELL,CANAL",
                1,
                "ICAR-CPRI strongly warns against planting Potato near/after Tomato, Brinjal, or Chilli; Maize serves as a non-host break suppressing Late Blight debris and soil nematodes.",
                "Breaks dense soil compaction left after ridge-and-furrow potato harvesting and recycles leftover tuber nutrients.",
                "Confirm Fall Armyworm monitoring at whorl stage and verify local market/fodder demand; yield varies with rainfall distribution in rainfed Hassan belts.",
                "ICAR-Central Potato Research Institute (cpri.icar.gov.in)"
        );

        upsertRotation(
                "potato-to-greengram",
                "potato", "Solanaceae",
                "Green Gram / Cowpea + Sunn Hemp", "Fabaceae (Legume / Green Manure)",
                "RED_LOAM,LATERITE,BLACK_COTTON", "KHARIF,ZAID", "RAINFED,DRIP",
                2,
                "Short-cycle legume or green manure break restores organic carbon after heavy potato tillage and reduces Phytophthora & bacterial wilt survival.",
                "Boosts soil organic matter and nitrogen availability for the subsequent cropping cycle while suppressing broadleaf weeds.",
                "Requires timely incorporation before flowering if used as green manure; consult local RSK if soil pH is strongly acidic (<5.5).",
                "ICAR-CPRI & UAS Bengaluru Agronomy Guidelines"
        );

        upsertRotation(
                "onion-to-sorghum-maize",
                "onion", "Amaryllidaceae",
                "Sorghum (Jowar) / Maize", "Poaceae (Cereal)",
                "BLACK_COTTON,RED_LOAM,ALLUVIAL", "KHARIF,RABI", "RAINFED,BOREWELL,CANAL",
                1,
                "ICAR-DOGR recommends rotating away from Allium species (onion/garlic) to break Purple Blotch (Alternaria porri) spores surviving on field debris.",
                "Deeper cereal root architecture opens heavy black cotton soils in Dharwad and Gadag and prevents shallow nutrient mining.",
                "Destroy or deep-plough infected onion residues prior to sowing; DOGR recommends up to a 2-3 year Allium break where Purple Blotch is endemic.",
                "ICAR-DOGR (dogr.res.in) — Dharwad/Gadag Onion Guidelines"
        );

        upsertRotation(
                "onion-to-chickpea",
                "onion", "Amaryllidaceae",
                "Chickpea (Bengal Gram) / Green Gram", "Fabaceae (Pulse)",
                "BLACK_COTTON,ALLUVIAL", "RABI", "RAINFED,BOREWELL",
                2,
                "Pulse rotation in Karnataka Rabi black-soil tracts cuts foliar fungal carryover from Kharif onion while adding residual soil nitrogen.",
                "Enriches nitrogen balance naturally via root nodules and helps suppress Allium-specific soil pathogens.",
                "Ensure pre-sowing seed treatment with Trichoderma against chickpea wilt in poorly drained black cotton soils.",
                "ICAR-DOGR & UAS Dharwad/Bengaluru Cropping Systems"
        );

        upsertRotation(
                "chilli-to-millet-pulses",
                "green chilli", "Solanaceae",
                "Finger Millet (Ragi) / Pigeonpea (Tur)", "Poaceae / Fabaceae",
                "RED_LOAM,BLACK_COTTON,LATERITE", "KHARIF", "RAINFED,BOREWELL",
                1,
                "Interrupts invasive Black Thrips (Thrips parvispinus) and Solanaceae anthracnose/die-back carryover caused by consecutive chilli monoculture.",
                "Millet + Pigeonpea intercropping diversifies canopy microclimate, restores soil structure, and lowers fertilizer dependency.",
                "Clean field bund weeds prior to planting to avoid harbouring lingering thrips; verify spacing for intercrop combinations with RSK.",
                "UAS Bengaluru & ICAR-IIHR Chilli IPM Package (uasbangalore.edu.in)"
        );

        upsertRotation(
                "chilli-to-sunnhemp-frenchbean",
                "green chilli", "Solanaceae",
                "French Bean / Green Manure (Sunn Hemp)", "Fabaceae (Legume)",
                "RED_LOAM,ALLUVIAL", "RABI,ZAID", "DRIP,BOREWELL",
                2,
                "Utilizes existing drip bed infrastructure while breaking solanaceous wilt and thrips cycles on irrigated Karnataka horticulture plots.",
                "Replenishes nitrogen and organic carbon drained by long-duration multi-picking green chilli crops.",
                "Flush drip lines and sanitize old mulch/debris before transplanting beans; check Soil Health Card boron/zinc levels.",
                "ICAR-IIHR Horticulture Cropping Guidelines (iihr.res.in)"
        );

        upsertRotation(
                "brinjal-to-maize-cowpea",
                "brinjal", "Solanaceae",
                "Maize or Cowpea (Non-Solanaceae)", "Poaceae / Fabaceae",
                "RED_LOAM,BLACK_COTTON,LATERITE,ALLUVIAL", "KHARIF,RABI", "RAINFED,DRIP,BOREWELL",
                1,
                "Brinjal Shoot & Fruit Borer (Leucinodes orbonalis) and Bacterial Wilt target Solanaceae hosts; rotating to Maize or Cowpea starves overwintering larvae and soil inoculum.",
                "Improves soil aeration, breaks pest pupation cycles, and recovers soil organic nitrogen if legume residues are turned in.",
                "Never follow Brinjal directly with Tomato, Potato, or Chilli. Infested previous crop stems/fruits must be destroyed off-field.",
                "ICAR-IIHR & UAS Bengaluru Vegetable IPM (iihr.res.in)"
        );
    }

    private void upsertRotation(
            String slug, String prevNorm, String prevFamily,
            String nextCrop, String nextFamily,
            String soilTypes, String seasons, String irrigationTypes,
            int priorityRank, String rationale, String soilBenefit, String cautions, String sourceLabel) {

        CropRotationRule rule = rotationRuleRepository.findBySlug(slug).orElseGet(CropRotationRule::new);
        rule.setSlug(slug);
        rule.setPreviousCropNormalized(prevNorm);
        rule.setPreviousCropFamily(prevFamily);
        rule.setRecommendedNextCrop(nextCrop);
        rule.setRecommendedFamily(nextFamily);
        rule.setSuitableSoilTypes(soilTypes);
        rule.setSuitableSeasons(seasons);
        rule.setSuitableIrrigationTypes(irrigationTypes);
        rule.setPriorityRank(priorityRank);
        rule.setAgronomicRationale(rationale);
        rule.setSoilBenefitSummary(soilBenefit);
        rule.setCautionsAndLimitations(cautions);
        rule.setSourceLabel(sourceLabel);
        rule.setLastVerifiedAt(VERIFIED_DATE);
        rotationRuleRepository.save(rule);
    }

    private String capitalizeWords(String input) {
        String[] parts = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                if (i > 0) sb.append(' ');
                sb.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));
            }
        }
        return sb.toString();
    }
}
