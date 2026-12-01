package com.mandiwise.insight.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mandiwise.insight.dto.DistrictWeatherSnapshotDto;
import com.mandiwise.recommendation.model.DistrictLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WeatherForecastService {

    private static final Logger log = LoggerFactory.getLogger(WeatherForecastService.class);
    private static final long CACHE_TTL_MS = 3L * 60 * 60 * 1000;
    private static final String OPEN_METEO_URL =
            "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}"
                    + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum"
                    + "&forecast_days=14&timezone=Asia%2FKolkata";

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, CachedWeather> cache = new ConcurrentHashMap<>();

    @Autowired
    public WeatherForecastService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(4000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public WeatherForecastService(RestClient restClient) {
        this.restClient = restClient;
    }

    public DistrictWeatherSnapshotDto get14DayOutlook(String district, String season) {
        if (district == null || district.isBlank()) {
            return buildSeasonalFallback("Karnataka (Statewide)", season);
        }

        Optional<DistrictLocation> locOpt = DistrictLocation.findByName(district);
        if (locOpt.isEmpty()) {
            return buildSeasonalFallback(district.trim(), season);
        }

        DistrictLocation loc = locOpt.get();
        String cacheKey = loc.getDistrictName().toLowerCase(Locale.ROOT);
        CachedWeather cached = cache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.snapshot;
        }

        try {
            String raw = restClient.get()
                    .uri(OPEN_METEO_URL, loc.getLatitude(), loc.getLongitude())
                    .retrieve()
                    .body(String.class);

            DistrictWeatherSnapshotDto live = parseOpenMeteoResponse(loc.getDistrictName(), raw);
            if (live != null) {
                cache.put(cacheKey, new CachedWeather(live, System.currentTimeMillis() + CACHE_TTL_MS));
                return live;
            }
        } catch (Exception ex) {
            log.warn("Open-Meteo live forecast unavailable for {}: {}. Using IMD Karnataka seasonal normal.",
                    loc.getDistrictName(), ex.getMessage());
        }

        return buildSeasonalFallback(loc.getDistrictName(), season);
    }

    private DistrictWeatherSnapshotDto parseOpenMeteoResponse(String districtName, String raw) throws Exception {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        JsonNode root = objectMapper.readTree(raw);
        JsonNode daily = root.path("daily");
        JsonNode maxArr = daily.path("temperature_2m_max");
        JsonNode minArr = daily.path("temperature_2m_min");
        JsonNode rainArr = daily.path("precipitation_sum");

        if (!maxArr.isArray() || maxArr.isEmpty() || !minArr.isArray() || minArr.isEmpty()) {
            return null;
        }

        int days = Math.min(maxArr.size(), minArr.size());
        double sumMax = 0.0;
        double sumMin = 0.0;
        double totalRain = 0.0;
        int rainyDays = 0;

        for (int i = 0; i < days; i++) {
            sumMax += maxArr.get(i).asDouble();
            sumMin += minArr.get(i).asDouble();
            if (rainArr.isArray() && i < rainArr.size()) {
                double mm = Math.max(0.0, rainArr.get(i).asDouble());
                totalRain += mm;
                if (mm >= 1.0) {
                    rainyDays++;
                }
            }
        }

        DistrictWeatherSnapshotDto dto = new DistrictWeatherSnapshotDto();
        dto.setDistrict(districtName);
        dto.setAvgTempMaxC(round1(sumMax / days));
        dto.setAvgTempMinC(round1(sumMin / days));
        dto.setTotalRain14dMm(round1(totalRain));
        dto.setRainyDaysCount(rainyDays);
        dto.setOutlookWindowLabel("Next " + days + " days (Live Forecast)");
        dto.setLiveForecast(true);
        dto.setSourceLabel("Open-Meteo Forecast API (ECMWF/GFS)");
        dto.setSourceUrl("https://open-meteo.com");
        dto.setRetrievedAt(OffsetDateTime.now());
        return dto;
    }

    private DistrictWeatherSnapshotDto buildSeasonalFallback(String districtLabel, String season) {
        String effectiveSeason = resolveSeason(season);
        double minC;
        double maxC;
        double rainMm;
        int rainyDays;

        switch (effectiveSeason) {
            case "KHARIF" -> {
                minC = 21.0;
                maxC = 29.5;
                rainMm = 82.0;
                rainyDays = 7;
            }
            case "ZAID" -> {
                minC = 22.5;
                maxC = 34.5;
                rainMm = 18.0;
                rainyDays = 2;
            }
            default -> { // RABI
                minC = 16.5;
                maxC = 28.5;
                rainMm = 12.0;
                rainyDays = 1;
            }
        }

        DistrictWeatherSnapshotDto dto = new DistrictWeatherSnapshotDto();
        dto.setDistrict(districtLabel);
        dto.setAvgTempMinC(minC);
        dto.setAvgTempMaxC(maxC);
        dto.setTotalRain14dMm(rainMm);
        dto.setRainyDaysCount(rainyDays);
        dto.setOutlookWindowLabel("14-Day " + effectiveSeason + " Seasonal Normal");
        dto.setLiveForecast(false);
        dto.setSourceLabel("IMD Karnataka Climatological Normal (" + effectiveSeason + " fallback)");
        dto.setSourceUrl("https://mausam.imd.gov.in");
        dto.setRetrievedAt(OffsetDateTime.now());
        return dto;
    }

    private String resolveSeason(String season) {
        if (season != null && !season.isBlank()) {
            String upper = season.trim().toUpperCase(Locale.ROOT);
            if ("KHARIF".equals(upper) || "RABI".equals(upper) || "ZAID".equals(upper)) {
                return upper;
            }
        }
        int month = LocalDate.now().getMonthValue();
        if (month >= 6 && month <= 9) return "KHARIF";
        if (month >= 3 && month <= 5) return "ZAID";
        return "RABI";
    }

    private double round1(double val) {
        return BigDecimal.valueOf(val).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private record CachedWeather(DistrictWeatherSnapshotDto snapshot, long expiresAtMs) {
        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMs;
        }
    }
}
