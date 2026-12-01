package com.mandiwise.insight;

import com.mandiwise.insight.dto.DistrictWeatherSnapshotDto;
import com.mandiwise.insight.service.WeatherForecastService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class WeatherForecastServiceTest {

    @Test
    @DisplayName("Parses Open-Meteo 14-day daily forecast and caches per district")
    void testParsesOpenMeteoForecastAndCaches() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        String json = """
                {
                  "daily": {
                    "time": ["2026-12-01", "2026-12-02", "2026-12-03"],
                    "temperature_2m_max": [28.0, 29.0, 27.0],
                    "temperature_2m_min": [17.0, 18.0, 16.0],
                    "precipitation_sum": [0.0, 4.5, 0.5]
                  }
                }
                """;

        server.expect(once(), requestTo(containsString("api.open-meteo.com/v1/forecast")))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        WeatherForecastService service = new WeatherForecastService(builder.build());

        DistrictWeatherSnapshotDto first = service.get14DayOutlook("Kolar", "RABI");
        DistrictWeatherSnapshotDto second = service.get14DayOutlook("Kolar", "RABI");

        server.verify();
        assertThat(first.isLiveForecast()).isTrue();
        assertThat(first.getDistrict()).isEqualTo("Kolar");
        assertThat(first.getAvgTempMaxC()).isEqualTo(28.0);
        assertThat(first.getAvgTempMinC()).isEqualTo(17.0);
        assertThat(first.getTotalRain14dMm()).isEqualTo(5.0);
        assertThat(first.getRainyDaysCount()).isEqualTo(1); // >= 1.0mm
        assertThat(first.getSourceLabel()).contains("Open-Meteo");
        assertThat(second.isLiveForecast()).isTrue();
    }

    @Test
    @DisplayName("Falls back gracefully to IMD Karnataka seasonal normal when Open-Meteo fails or district is blank")
    void testFallbackWhenOpenMeteoFailsOrDistrictBlank() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(once(), requestTo(containsString("api.open-meteo.com/v1/forecast")))
                .andRespond(withServerError());

        WeatherForecastService service = new WeatherForecastService(builder.build());

        DistrictWeatherSnapshotDto offlineFallback = service.get14DayOutlook("Dharwad", "KHARIF");
        DistrictWeatherSnapshotDto blankDistrict = service.get14DayOutlook(null, "RABI");

        server.verify();
        assertThat(offlineFallback.isLiveForecast()).isFalse();
        assertThat(offlineFallback.getDistrict()).isEqualTo("Dharwad");
        assertThat(offlineFallback.getSourceLabel()).contains("IMD");
        assertThat(offlineFallback.getTotalRain14dMm()).isGreaterThan(0.0);

        assertThat(blankDistrict.isLiveForecast()).isFalse();
        assertThat(blankDistrict.getDistrict()).isEqualTo("Karnataka (Statewide)");
        assertThat(blankDistrict.getOutlookWindowLabel()).isNotBlank();
        assertThat(LocalDate.now()).isNotNull();
    }
}
