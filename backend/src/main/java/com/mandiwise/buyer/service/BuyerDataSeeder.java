package com.mandiwise.buyer.service;

import com.mandiwise.buyer.entity.Buyer;
import com.mandiwise.buyer.entity.BuyerCommodity;
import com.mandiwise.buyer.repository.BuyerRepository;
import com.mandiwise.market.entity.Commodity;
import com.mandiwise.market.repository.CommodityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class BuyerDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(BuyerDataSeeder.class);

    private final BuyerRepository buyerRepository;
    private final CommodityRepository commodityRepository;

    public BuyerDataSeeder(BuyerRepository buyerRepository, CommodityRepository commodityRepository) {
        this.buyerRepository = buyerRepository;
        this.commodityRepository = commodityRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(2) // Run after CanonicalDataSeeder so commodities exist
    @Transactional
    public void seedBuyers() {
        if (buyerRepository.count() > 0) {
            log.info("Buyers already seeded (count: {}). Skipping seeder.", buyerRepository.count());
            return;
        }

        log.info("Seeding realistic Karnataka Highway Corridor buyers...");

        // Load commodities
        Map<String, Commodity> commodityMap = new HashMap<>();
        for (Commodity c : commodityRepository.findAll()) {
            commodityMap.put(c.getNormalizedName().toLowerCase(), c);
            commodityMap.put(c.getName().toLowerCase(), c);
        }

        Commodity tomato = commodityMap.get("tomato");
        Commodity potato = commodityMap.get("potato");
        Commodity onion = commodityMap.get("onion");
        Commodity chilli = commodityMap.getOrDefault("green chilli", commodityMap.get("chilli"));
        Commodity brinjal = commodityMap.get("brinjal");

        List<Buyer> buyersToSave = new ArrayList<>();

        // =========================================================================
        // CORRIDOR 1: NH-75 (Kolar -> Bengaluru Rural / Hoskote -> Bengaluru Urban)
        // =========================================================================

        // 1. Kolar (Origin)
        Buyer b1 = new Buyer(
                "Sri Manjunatha Agro Aggregators", "AGRO_PROCESSOR", "Manjunath Gowda",
                "+91 94481 23401", "manjunath.agro@kolarfarmers.in", "APMC Market Yard Road, Kolar",
                "Kolar", "Karnataka", "NH-75", "Near Kolar APMC Gate 2",
                new BigDecimal("13.1367"), new BigDecimal("78.1291"),
                "VERIFIED", "APMC Licensed Bulk Aggregator & FSSAI Registered"
        );
        b1.setOperatingHours("05:30 AM - 08:30 PM");
        addCommodity(b1, tomato, 2500, "25.00", "22.00", "30.00", "Grade B");
        addCommodity(b1, potato, 1800, "21.50", "18.00", "26.00", "Grade B");
        buyersToSave.add(b1);

        Buyer b2 = new Buyer(
                "Venkateshwara Cold Store & Processing", "AGRO_PROCESSOR", "Venkatesh Rao",
                "+91 98450 34120", "procurement@vcs-kolar.com", "Tamaka Industrial Area, Kolar",
                "Kolar", "Karnataka", "NH-75", "NH-75 Tamaka Exit, 5km from Kolar",
                new BigDecimal("13.1189"), new BigDecimal("78.1023"),
                "VERIFIED", "ISO 22000 Certified Cold Storage & Puree Processing Plant"
        );
        addCommodity(b2, tomato, 4000, "25.50", "22.00", "32.00", "Grade A");
        buyersToSave.add(b2);

        Buyer b3 = new Buyer(
                "Kolar Farmgate Vegetable Direct Pool", "COMMUNITY_COLLECTIVE", "Anand Kumar",
                "+91 97412 88910", "kolarpool@farmerdirect.org", "Vokkaleri Village Road, Kolar",
                "Kolar", "Karnataka", "NH-75", "Vokkaleri Cross, NH-75",
                new BigDecimal("13.0850"), new BigDecimal("78.1420"),
                "UNVERIFIED", "Local Farmer-run direct procurement pool (Community Listed)"
        );
        addCommodity(b3, tomato, 1200, "24.50", "22.00", "28.00", "Grade B");
        addCommodity(b3, onion, 800, "29.00", "26.00", "36.00", "Grade B");
        buyersToSave.add(b3);

        // 2. Hoskote / Bengaluru Rural (En-Route Waypoint)
        Buyer b4 = new Buyer(
                "Hotel Mayura Highway Grand & Restaurant", "RESTAURANT_DHABA", "Chandrashekar M",
                "+91 99001 56789", "mayura.highway@gmail.com", "NH-75 Hoskote Bypass, KM 32",
                "Bengaluru Rural", "Karnataka", "NH-75", "Hoskote Highway Toll Plaza, KM 32",
                new BigDecimal("13.0722"), new BigDecimal("77.7981"),
                "VERIFIED", "FSSAI Registered Highway Food Hub (Consumes 400kg fresh daily)"
        );
        b4.setOperatingHours("24 Hours Open");
        addCommodity(b4, tomato, 500, "26.00", "22.00", "34.00", "Grade A");
        addCommodity(b4, onion, 400, "31.00", "26.00", "40.00", "Grade B");
        addCommodity(b4, potato, 300, "22.00", "18.00", "28.00", "Grade B");
        buyersToSave.add(b4);

        Buyer b5 = new Buyer(
                "Sri Krishna Garden Highway Dhaba", "RESTAURANT_DHABA", "Ramesh Yadav",
                "+91 98862 11045", "krishnagarden.nh75@gmail.com", "NH-75 Old Madras Road, Hoskote",
                "Bengaluru Rural", "Karnataka", "NH-75", "Next to Reliance Highway Fuel Station",
                new BigDecimal("13.0645"), new BigDecimal("77.7820"),
                "VERIFIED", "Popular trucker & traveler highway dhaba, spot cash settlement"
        );
        addCommodity(b5, tomato, 350, "25.50", "22.00", "32.00", "Grade B");
        addCommodity(b5, chilli, 150, "54.00", "45.00", "68.00", "Grade B");
        buyersToSave.add(b5);

        Buyer b6 = new Buyer(
                "Sri Sai Grand Caterers & Events Hub", "BULK_CATERER", "Santhosh Reddy",
                "+91 94490 67123", "orders@saigrandcaterers.com", "Kadirappa Industrial Area, Hoskote",
                "Bengaluru Rural", "Karnataka", "NH-75", "Near Hoskote Industrial Gate 3",
                new BigDecimal("13.0580"), new BigDecimal("77.7710"),
                "VERIFIED", "Direct wedding & convention bulk kitchen, buys up to 2,000 kg"
        );
        addCommodity(b6, tomato, 1500, "26.50", "22.00", "35.00", "Grade A");
        addCommodity(b6, potato, 1200, "22.50", "18.00", "28.00", "Grade B");
        addCommodity(b6, brinjal, 600, "25.00", "20.00", "32.00", "Grade B");
        buyersToSave.add(b6);

        Buyer b7 = new Buyer(
                "Hoskote Highway Roadside Aggregators", "WHOLESALER_APMC", "Muniraju B",
                "+91 97314 55670", "muniraju.veg@rediffmail.com", "Dandupalya Toll Exit, NH-75",
                "Bengaluru Rural", "Karnataka", "NH-75", "NH-75 Dandupalya Service Road",
                new BigDecimal("13.0610"), new BigDecimal("77.7650"),
                "UNVERIFIED", "Roadside transit collection counter for small vehicles"
        );
        addCommodity(b7, tomato, 1000, "24.00", "22.00", "29.00", "Grade B");
        buyersToSave.add(b7);

        // 3. Bengaluru Urban (Destination)
        Buyer b8 = new Buyer(
                "Prestige Shantiniketan Apartment Consumer Collective", "COMMUNITY_COLLECTIVE", "Deepa Krishnan",
                "+91 98455 99012", "freshproduce@psncommunity.in", "Whitefield Main Road, ITPL Area",
                "Bengaluru Urban", "Karnataka", "NH-75", "Whitefield Main Gate, 3000-Flat Society",
                new BigDecimal("12.9892"), new BigDecimal("77.7280"),
                "VERIFIED", "Apartment RWA farm-to-table collective (Zero middleman, weekly direct buy)"
        );
        addCommodity(b8, tomato, 1200, "27.50", "22.00", "36.00", "Grade A");
        addCommodity(b8, potato, 1000, "23.00", "18.00", "30.00", "Grade A");
        addCommodity(b8, onion, 1000, "32.00", "26.00", "42.00", "Grade A");
        buyersToSave.add(b8);

        Buyer b9 = new Buyer(
                "Biryani Zone & Coastal Kitchens Chain", "RESTAURANT_DHABA", "Mohammed Farooq",
                "+91 99451 88321", "supply@biryanizone.in", "100 Feet Road, Indiranagar",
                "Bengaluru Urban", "Karnataka", "NH-75", "Old Airport Road & Indiranagar Depot",
                new BigDecimal("12.9719"), new BigDecimal("77.6412"),
                "VERIFIED", "14-outlet cloud kitchen network, weekly contracts with direct farmers"
        );
        addCommodity(b9, onion, 1500, "31.50", "26.00", "40.00", "Grade B");
        addCommodity(b9, tomato, 1000, "26.00", "22.00", "34.00", "Grade B");
        buyersToSave.add(b9);

        Buyer b10 = new Buyer(
                "Nandini Deluxe Andhra Mess Group", "RESTAURANT_DHABA", "Subba Rao",
                "+91 98802 44310", "nandinideluxe@gmail.com", "80 Feet Road, Koramangala 4th Block",
                "Bengaluru Urban", "Karnataka", "NH-75", "Koramangala Commercial Hub",
                new BigDecimal("12.9352"), new BigDecimal("77.6245"),
                "VERIFIED", "High-volume traditional Andhra restaurant group, daily fresh produce intake"
        );
        addCommodity(b10, chilli, 300, "55.00", "45.00", "70.00", "Grade A");
        addCommodity(b10, tomato, 800, "26.50", "22.00", "35.00", "Grade A");
        buyersToSave.add(b10);

        // =========================================================================
        // CORRIDOR 2: NH-48 (Belagavi -> Dharwad -> Hubballi -> Haveri -> Bengaluru)
        // =========================================================================

        Buyer b11 = new Buyer(
                "Malaprabha Farmers Producer Organization", "COMMUNITY_COLLECTIVE", "Basavaraj Patil",
                "+91 94483 12900", "fpo.malaprabha@karnataka.gov.in", "Bailhongal Road, Belagavi",
                "Belagavi", "Karnataka", "NH-48", "NH-48 Belagavi Bypass Interchange",
                new BigDecimal("15.8617"), new BigDecimal("74.5089"),
                "VERIFIED", "Government-recognized FPO with 850 farmer members"
        );
        addCommodity(b11, onion, 3000, "29.50", "26.00", "38.00", "Grade B");
        addCommodity(b11, potato, 2000, "21.00", "18.00", "27.00", "Grade B");
        buyersToSave.add(b11);

        Buyer b12 = new Buyer(
                "Dharwad Highway Comforts & Garden Dhaba", "RESTAURANT_DHABA", "Shivanand Hiremath",
                "+91 98458 77120", "dharwadcomforts@gmail.com", "PB Road, NH-48 Dharwad Tollway",
                "Dharwad", "Karnataka", "NH-48", "NH-48 Dharwad Tollway Exit KM 412",
                new BigDecimal("15.4589"), new BigDecimal("75.0078"),
                "VERIFIED", "North Karnataka vegetarian highway dining complex"
        );
        addCommodity(b12, onion, 500, "30.00", "26.00", "38.00", "Grade B");
        addCommodity(b12, brinjal, 400, "24.50", "20.00", "32.00", "Grade B");
        buyersToSave.add(b12);

        Buyer b13 = new Buyer(
                "Kamath Upachar Highway Food Court", "RESTAURANT_DHABA", "Vittal Kamath",
                "+91 99014 33211", "supply.haveri@kamathgroup.com", "NH-48 Highway Service Road, Haveri",
                "Haveri", "Karnataka", "NH-48", "NH-48 Haveri Highway Exit, KM 320",
                new BigDecimal("14.7950"), new BigDecimal("75.4020"),
                "VERIFIED", "Famous multi-brand highway transit food stop on NH-48"
        );
        addCommodity(b13, tomato, 600, "26.00", "22.00", "34.00", "Grade A");
        addCommodity(b13, potato, 500, "22.00", "18.00", "28.00", "Grade B");
        buyersToSave.add(b13);

        Buyer b14 = new Buyer(
                "Davanagere Benne Dosa Central Sourcing", "RESTAURANT_DHABA", "Veeresh Bellad",
                "+91 97422 66500", "bennedosa.central@davanagere.in", "Ring Road, Davanagere",
                "Davanagere", "Karnataka", "NH-48", "NH-48 Davanagere South Tollway",
                new BigDecimal("14.4644"), new BigDecimal("75.9218"),
                "VERIFIED", "Authentic Davanagere butter dosa hotel consortium"
        );
        addCommodity(b14, potato, 1000, "22.50", "18.00", "29.00", "Grade A");
        addCommodity(b14, onion, 800, "30.50", "26.00", "39.00", "Grade B");
        buyersToSave.add(b14);

        Buyer b15 = new Buyer(
                "Chitradurga Fort View Caterers", "BULK_CATERER", "Thippeswamy K",
                "+91 94488 44109", "chitradurgacaterers@gmail.com", "Kelagote Highway Junction, Chitradurga",
                "Chitradurga", "Karnataka", "NH-48", "NH-48 Kelagote Junction, KM 198",
                new BigDecimal("14.2280"), new BigDecimal("76.4010"),
                "VERIFIED", "State highway catering services for mega wedding halls"
        );
        addCommodity(b15, onion, 1200, "30.00", "26.00", "38.00", "Grade B");
        addCommodity(b15, tomato, 1000, "25.00", "22.00", "32.00", "Grade B");
        buyersToSave.add(b15);

        Buyer b16 = new Buyer(
                "Tumkur Highway Mega Logistics Dhaba", "RESTAURANT_DHABA", "Kempegowda N",
                "+91 98860 99401", "tumkurdhaba@yahoo.in", "Kyathsandra Toll Plaza, NH-48",
                "Tumakuru", "Karnataka", "NH-48", "Near Kyathsandra Thatte Idli Hub",
                new BigDecimal("13.3400"), new BigDecimal("77.1000"),
                "VERIFIED", "Historic 24-hr transit stop for trucks & passenger cars"
        );
        addCommodity(b16, potato, 700, "21.50", "18.00", "27.00", "Grade B");
        addCommodity(b16, tomato, 600, "25.50", "22.00", "33.00", "Grade B");
        buyersToSave.add(b16);

        Buyer b17 = new Buyer(
                "Sobha City Apartment Residents Cooperative", "COMMUNITY_COLLECTIVE", "Naveen Chander",
                "+91 98450 11987", "greengrocery@sobhacity.org", "Thanisandra Main Road, Bengaluru",
                "Bengaluru Urban", "Karnataka", "NH-48", "Thanisandra Highway Exit, North Bengaluru",
                new BigDecimal("13.0650"), new BigDecimal("77.6250"),
                "VERIFIED", "Gated township community buying direct farm fresh produce"
        );
        addCommodity(b17, tomato, 1500, "27.00", "22.00", "35.00", "Grade A");
        addCommodity(b17, potato, 1200, "23.00", "18.00", "30.00", "Grade A");
        addCommodity(b17, onion, 1200, "32.00", "26.00", "42.00", "Grade A");
        buyersToSave.add(b17);

        // =========================================================================
        // CORRIDOR 3: NH-275 (Mysuru -> Mandya -> Ramanagara -> Bengaluru Urban)
        // =========================================================================

        Buyer b18 = new Buyer(
                "Chamundi Agro Sourcing & Cold Unit", "AGRO_PROCESSOR", "Lingaraju M",
                "+91 94480 55123", "chamundi.agro@mysuru.in", "Hebbal Industrial Area, Mysuru",
                "Mysuru", "Karnataka", "NH-275", "NH-275 Hebbal Ring Road Flyover",
                new BigDecimal("12.3520"), new BigDecimal("76.6110"),
                "VERIFIED", "Commercial fruit & vegetable cold storage warehouse"
        );
        addCommodity(b18, tomato, 3000, "25.00", "22.00", "32.00", "Grade B");
        addCommodity(b18, brinjal, 1500, "24.00", "20.00", "30.00", "Grade B");
        buyersToSave.add(b18);

        Buyer b19 = new Buyer(
                "Shivalli Highway Restaurant & Expressway Canteen", "RESTAURANT_DHABA", "Gopalakrishna",
                "+91 98863 44012", "shivalli.expressway@gmail.com", "Bengaluru-Mysuru Expressway, Mandya Bypass",
                "Mandya", "Karnataka", "NH-275", "Expressway Rest Area KM 88, Mandya",
                new BigDecimal("12.5250"), new BigDecimal("76.8980"),
                "VERIFIED", "High-traffic expressway rest-stop restaurant with daily fresh buying"
        );
        addCommodity(b19, tomato, 600, "26.50", "22.00", "35.00", "Grade A");
        addCommodity(b19, onion, 500, "31.00", "26.00", "40.00", "Grade B");
        buyersToSave.add(b19);

        Buyer b20 = new Buyer(
                "Ramanagara Silk City Caterers", "BULK_CATERER", "Syed Mansoor",
                "+91 97410 22980", "silkcitycaterers@gmail.com", "Main Road, Ramanagara Town",
                "Ramanagara", "Karnataka", "NH-275", "NH-275 Ramanagara Tollway Exit",
                new BigDecimal("12.7210"), new BigDecimal("77.2790"),
                "VERIFIED", "Catering large industrial canteens along Bidadi-Ramanagara corridor"
        );
        addCommodity(b20, tomato, 1200, "26.00", "22.00", "33.00", "Grade B");
        addCommodity(b20, brinjal, 800, "25.00", "20.00", "32.00", "Grade B");
        buyersToSave.add(b20);

        Buyer b21 = new Buyer(
                "Channapatna Highway Refreshments Dhaba", "RESTAURANT_DHABA", "Manjunatha Swamy",
                "+91 96112 88450", "channapatna.dhaba@rediffmail.com", "Expressway Service Road, Channapatna",
                "Ramanagara", "Karnataka", "NH-275", "Near Channapatna Crafts Park Exit",
                new BigDecimal("12.6510"), new BigDecimal("77.2050"),
                "UNVERIFIED", "Local highway eatery sourcing fresh vegetables directly from passing vehicles"
        );
        addCommodity(b21, tomato, 300, "25.00", "22.00", "31.00", "Grade B");
        buyersToSave.add(b21);

        Buyer b22 = new Buyer(
                "Brigade Gateway Bulk Buyers Society", "COMMUNITY_COLLECTIVE", "Arun Kumar Swamy",
                "+91 99002 66780", "communityprocure@brigadegateway.org", "Malleswaram-Rajajinagar, Bengaluru",
                "Bengaluru Urban", "Karnataka", "NH-275", "Brigade Gateway Malleswaram Campus",
                new BigDecimal("13.0110"), new BigDecimal("77.5550"),
                "VERIFIED", "1,200 apartment resident association bulk buying collective"
        );
        addCommodity(b22, tomato, 1000, "27.50", "22.00", "36.00", "Grade A");
        addCommodity(b22, onion, 1000, "32.50", "26.00", "42.00", "Grade A");
        buyersToSave.add(b22);

        // =========================================================================
        // CORRIDOR 4: NH-44 (Chikkaballapur -> Devanahalli -> Bengaluru Urban)
        // =========================================================================

        Buyer b23 = new Buyer(
                "Nandi Hills Agro Processing Consortium", "AGRO_PROCESSOR", "Dr. Prabhakar Rao",
                "+91 94481 00219", "nandiagro@horticulture.org", "Sidlaghatta Road, Chikkaballapur",
                "Chikkaballapur", "Karnataka", "NH-44", "NH-44 Chikkaballapur Bypass Exit",
                new BigDecimal("13.4325"), new BigDecimal("77.7275"),
                "VERIFIED", "High-tech dehydration and vacuum packing export unit"
        );
        addCommodity(b23, tomato, 3500, "26.00", "22.00", "34.00", "Grade A");
        addCommodity(b23, chilli, 1000, "56.00", "45.00", "72.00", "Grade A");
        buyersToSave.add(b23);

        Buyer b24 = new Buyer(
                "Kempegowda Airport Highway Transit Kitchens", "BULK_CATERER", "Kiran Verghese",
                "+91 98452 77109", "kitchens@airportcaterers.in", "Airport Trumpet Flyover Road, Devanahalli",
                "Bengaluru Rural", "Karnataka", "NH-44", "NH-44 Airport Toll Plaza KM 22",
                new BigDecimal("13.2410"), new BigDecimal("77.7120"),
                "VERIFIED", "Airline & airport staff industrial catering commissary"
        );
        b24.setOperatingHours("24 Hours Open");
        addCommodity(b24, tomato, 1500, "27.00", "22.00", "36.00", "Grade A");
        addCommodity(b24, potato, 1200, "23.50", "18.00", "30.00", "Grade A");
        addCommodity(b24, onion, 1200, "32.00", "26.00", "42.00", "Grade A");
        buyersToSave.add(b24);

        Buyer b25 = new Buyer(
                "Nandi Upachar Highway Restaurant", "RESTAURANT_DHABA", "Nagaraj Murthy",
                "+91 99011 22340", "nandiupachar@gmail.com", "NH-44 Devanahalli Bypass, KM 35",
                "Bengaluru Rural", "Karnataka", "NH-44", "NH-44 Devanahalli Bypass",
                new BigDecimal("13.2550"), new BigDecimal("77.7180"),
                "VERIFIED", "Popular highway pure-vegetarian breakfast & lunch stop"
        );
        addCommodity(b25, tomato, 500, "26.00", "22.00", "34.00", "Grade A");
        addCommodity(b25, chilli, 200, "54.00", "45.00", "68.00", "Grade B");
        buyersToSave.add(b25);

        // =========================================================================
        // CORRIDOR 5: NH-50 (Kalaburagi -> Yadgir -> Raichur -> Ballari)
        // =========================================================================

        Buyer b26 = new Buyer(
                "Gulbarga Pulses & Onion Processors", "AGRO_PROCESSOR", "Mallikarjun Khuba",
                "+91 94482 99014", "gulbarga.agro@rediffmail.com", "Kapnoor Industrial Area, Kalaburagi",
                "Kalaburagi", "Karnataka", "NH-50", "NH-50 Kapnoor Flyover",
                new BigDecimal("17.3297"), new BigDecimal("76.8343"),
                "VERIFIED", "Commercial grading and bulk packaging plant"
        );
        addCommodity(b26, onion, 4000, "29.00", "26.00", "37.00", "Grade B");
        buyersToSave.add(b26);

        Buyer b27 = new Buyer(
                "Jindal Steel City Township Caterers", "BULK_CATERER", "Anil Sharma",
                "+91 98864 11200", "townshipcanteen@jindalsteel.com", "Vidyanagar Township, Toranagallu",
                "Ballari", "Karnataka", "NH-50", "NH-50 Toranagallu Industrial Junction",
                new BigDecimal("15.2010"), new BigDecimal("76.6580"),
                "VERIFIED", "Feeds 15,000 industrial township residents daily"
        );
        addCommodity(b27, onion, 2500, "30.50", "26.00", "40.00", "Grade B");
        addCommodity(b27, potato, 2000, "22.50", "18.00", "29.00", "Grade B");
        addCommodity(b27, tomato, 2000, "26.00", "22.00", "34.00", "Grade B");
        buyersToSave.add(b27);

        Buyer b28 = new Buyer(
                "Ballari Roadside Onion & Veggie Depot", "WHOLESALER_APMC", "Somasekhar Reddy",
                "+91 97418 33201", "ballari.vegdepot@gmail.com", "Cowl Bazaar Highway Road, Ballari",
                "Ballari", "Karnataka", "NH-50", "NH-50 Ballari City Entrance",
                new BigDecimal("15.1394"), new BigDecimal("76.9214"),
                "UNVERIFIED", "Transit lot broker and aggregator at city borders"
        );
        addCommodity(b28, onion, 1500, "28.50", "26.00", "35.00", "Grade B");
        buyersToSave.add(b28);

        // Save all buyers and cascade commodities
        buyerRepository.saveAll(buyersToSave);
        log.info("Successfully seeded {} highway corridor agricultural buyers across Karnataka.", buyersToSave.size());
    }

    private void addCommodity(Buyer buyer, Commodity commodity, int capacityKg,
                              String quotedPrice, String mandiBenchmark, String retailPrice, String minGrade) {
        if (commodity == null) {
            return;
        }
        BuyerCommodity bc = new BuyerCommodity(
                buyer, commodity, capacityKg,
                new BigDecimal(quotedPrice),
                mandiBenchmark != null ? new BigDecimal(mandiBenchmark) : null,
                retailPrice != null ? new BigDecimal(retailPrice) : null,
                minGrade
        );
        buyer.addBuyerCommodity(bc);
    }
}
