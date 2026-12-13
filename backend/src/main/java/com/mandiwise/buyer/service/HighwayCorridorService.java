package com.mandiwise.buyer.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HighwayCorridorService {

    private String normalizeDistrictKey(String district) {
        String lower = district.trim().toLowerCase();
        if ("chikkaballapur".equals(lower)) return "chikkaballapura";
        return lower;
    }

    public static class CorridorRoute {
        private final String corridorName;
        private final List<String> fullPath;
        private final double totalDistanceKm;

        public CorridorRoute(String corridorName, List<String> fullPath, double totalDistanceKm) {
            this.corridorName = corridorName;
            this.fullPath = fullPath;
            this.totalDistanceKm = totalDistanceKm;
        }

        public String getCorridorName() {
            return corridorName;
        }

        public List<String> getFullPath() {
            return fullPath;
        }

        public double getTotalDistanceKm() {
            return totalDistanceKm;
        }
    }

    // Defined corridors as ordered lists of districts
    private static final Map<String, List<String>> CORRIDORS = new LinkedHashMap<>();
    private static final Map<String, Double> DISTRICT_PAIR_DISTANCES = new HashMap<>();

    static {
        CORRIDORS.put("NH-75", List.of(
                "kolar", "bengaluru rural", "bengaluru urban", "tumakuru", "hassan", "dakshina kannada"
        ));
        CORRIDORS.put("NH-48", List.of(
                "belagavi", "dharwad", "haveri", "davanagere", "chitradurga", "tumakuru", "bengaluru rural", "bengaluru urban"
        ));
        CORRIDORS.put("NH-275", List.of(
                "mysuru", "mandya", "ramanagara", "bengaluru urban"
        ));
        CORRIDORS.put("NH-44", List.of(
                "chikkaballapura", "bengaluru rural", "bengaluru urban"
        ));
        CORRIDORS.put("NH-50", List.of(
                "kalaburagi", "yadgir", "raichur", "ballari", "chitradurga"
        ));

        // Approximate highway driving distances between standard key hub pairs
        DISTRICT_PAIR_DISTANCES.put("kolar:bengaluru urban", 70.0);
        DISTRICT_PAIR_DISTANCES.put("kolar:bengaluru rural", 35.0);
        DISTRICT_PAIR_DISTANCES.put("bengaluru rural:bengaluru urban", 32.0);

        DISTRICT_PAIR_DISTANCES.put("belagavi:bengaluru urban", 505.0);
        DISTRICT_PAIR_DISTANCES.put("belagavi:dharwad", 75.0);
        DISTRICT_PAIR_DISTANCES.put("dharwad:haveri", 74.0);
        DISTRICT_PAIR_DISTANCES.put("haveri:davanagere", 72.0);
        DISTRICT_PAIR_DISTANCES.put("davanagere:chitradurga", 68.0);
        DISTRICT_PAIR_DISTANCES.put("chitradurga:tumakuru", 130.0);
        DISTRICT_PAIR_DISTANCES.put("tumakuru:bengaluru urban", 70.0);

        DISTRICT_PAIR_DISTANCES.put("mysuru:bengaluru urban", 145.0);
        DISTRICT_PAIR_DISTANCES.put("mysuru:mandya", 45.0);
        DISTRICT_PAIR_DISTANCES.put("mandya:ramanagara", 50.0);
        DISTRICT_PAIR_DISTANCES.put("ramanagara:bengaluru urban", 48.0);

        DISTRICT_PAIR_DISTANCES.put("chikkaballapura:bengaluru urban", 60.0);
        DISTRICT_PAIR_DISTANCES.put("chikkaballapura:bengaluru rural", 30.0);

        DISTRICT_PAIR_DISTANCES.put("kalaburagi:ballari", 280.0);
        DISTRICT_PAIR_DISTANCES.put("ballari:bengaluru urban", 310.0);
    }

    /**
     * Resolves the transit corridor between origin and destination districts.
     */
    public CorridorRoute findCorridorRoute(String origin, String destination) {
        if (origin == null || destination == null) {
            return new CorridorRoute("Inter-District Highway Route", List.of(), 50.0);
        }

        String orig = normalizeDistrictKey(origin);
        String dest = normalizeDistrictKey(destination);

        if (orig.equals(dest)) {
            return new CorridorRoute("Intra-District Local Highway", List.of(orig), 25.0);
        }

        // Check if both exist along any major corridor
        for (Map.Entry<String, List<String>> entry : CORRIDORS.entrySet()) {
            String corridorName = entry.getKey();
            List<String> path = entry.getValue();

            int idxOrig = path.indexOf(orig);
            int idxDest = path.indexOf(dest);

            if (idxOrig != -1 && idxDest != -1) {
                int start = Math.min(idxOrig, idxDest);
                int end = Math.max(idxOrig, idxDest);
                List<String> subPath = new ArrayList<>(path.subList(start, end + 1));
                if (idxOrig > idxDest) {
                    Collections.reverse(subPath);
                }

                double dist = calculateRouteDistance(subPath);
                return new CorridorRoute(corridorName, subPath, dist);
            }
        }

        // Default direct connector route
        List<String> fallbackPath = new ArrayList<>();
        fallbackPath.add(orig);
        if (!orig.contains("bengaluru") && !dest.contains("bengaluru")) {
            fallbackPath.add("bengaluru rural");
        }
        fallbackPath.add(dest);

        double dist = calculatePairDistance(orig, dest);
        return new CorridorRoute("State Highway Transit Corridor", fallbackPath, dist);
    }

    public double calculateRouteDistance(List<String> path) {
        if (path == null || path.size() <= 1) {
            return 25.0;
        }

        double total = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            total += calculatePairDistance(path.get(i), path.get(i + 1));
        }
        return total > 0 ? total : 60.0;
    }

    public double calculatePairDistance(String d1, String d2) {
        if (d1.equals(d2)) return 15.0;

        String key1 = d1 + ":" + d2;
        String key2 = d2 + ":" + d1;

        if (DISTRICT_PAIR_DISTANCES.containsKey(key1)) return DISTRICT_PAIR_DISTANCES.get(key1);
        if (DISTRICT_PAIR_DISTANCES.containsKey(key2)) return DISTRICT_PAIR_DISTANCES.get(key2);

        // Standard estimate
        return 65.0;
    }
}
