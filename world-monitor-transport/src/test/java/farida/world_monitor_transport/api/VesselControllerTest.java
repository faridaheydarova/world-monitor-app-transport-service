package farida.world_monitor_transport.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import farida.world_monitor_transport.api.GeoJson.Feature;
import farida.world_monitor_transport.api.GeoJson.Geometry;
import farida.world_monitor_transport.api.VesselViews.MapVessel;
import farida.world_monitor_transport.api.VesselViews.Position;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = VesselController.class,
        properties = "api.cors.allowed-origins=http://localhost:3000,http://localhost:5173")
class VesselControllerTest {

    private static final Instant NOW = Instant.parse("2026-12-22T12:00:00Z");
    private static final String URL = "/api/v1/vessels";

    @TestConfiguration
    static class FixedClock {
        @Bean
        Clock clock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mvc;

    @MockitoBean
    VesselQueryRepository vessels;

    @Test
    void latestPositionsAreGeoJson() throws Exception {
        when(vessels.findLatest(new BoundingBox(20, 59, 26, 61), NOW.minusSeconds(3600))).thenReturn(List.of(
                Feature.of(230000001L, Geometry.point(24.9, 60.1), new MapVessel(230000001L, "KAIE",
                        ShipCategory.CARGO, "FIHEL", NOW.minusSeconds(60), 11.5, 90.0, null))));

        mvc.perform(get(URL).param("bbox", "20,59,26,61"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/geo+json"))
                .andExpect(jsonPath("$.type").value("FeatureCollection"))
                .andExpect(jsonPath("$.attribution").value(VesselController.ATTRIBUTION))
                .andExpect(jsonPath("$.features[0].geometry.type").value("Point"))
                .andExpect(jsonPath("$.features[0].geometry.coordinates[0]").value(24.9))
                .andExpect(jsonPath("$.features[0].properties.category").value("CARGO"))
                .andExpect(jsonPath("$.features[0].properties.positionTime").value("2026-12-22T11:59:00Z"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "?bbox=1,2,3", "?bbox=a,b,c,d", "?bbox=26,59,20,61", "?bbox=-200,0,10,10", "?bbox=NaN,59,26,61",
            "?maxAgeMinutes=0", "?maxAgeMinutes=x", "/0", "/1234567890", "/abc", "/230000001/track?from=yesterday",
            "/230000001/track?from=2026-12-22T10:00:00Z&to=2026-12-22T09:00:00Z",
            "/230000001/track?from=2026-12-01T00:00:00Z&to=2026-12-20T00:00:00Z"})
    void invalidInputIsRejectedBeforeTheDatabase(String suffix) throws Exception {
        mvc.perform(get(URI.create(URL + suffix)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        verifyNoInteractions(vessels);
    }

    @Test
    void unknownVesselIsNotFound() throws Exception {
        when(vessels.findVessel(1)).thenReturn(Optional.empty());

        mvc.perform(get(URL + "/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Vessel 1 is not known"));
        mvc.perform(get(URL + "/1/track")).andExpect(status().isNotFound());
    }

    @Test
    void trackIsALineOverTheLast24HoursByDefault() throws Exception {
        when(vessels.exists(1)).thenReturn(true);
        when(vessels.findTrack(1, NOW.minusSeconds(86_400), NOW)).thenReturn(List.of(
                new Position(NOW.minusSeconds(120), 60.0, 24.0, 10.0, 90.0, 91, 0),
                new Position(NOW.minusSeconds(60), 60.0, 24.1, null, 90.0, 91, 0)));

        mvc.perform(get(URL + "/1/track"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.geometry.type").value("LineString"))
                .andExpect(jsonPath("$.geometry.coordinates[1][0]").value(24.1))
                .andExpect(jsonPath("$.properties.times[1]").value("2026-12-22T11:59:00Z"))
                .andExpect(jsonPath("$.properties.speedsKnots.length()").value(2));
    }

    @Test
    void trackWithoutPositionsHasNoGeometry() throws Exception {
        when(vessels.exists(1)).thenReturn(true);

        mvc.perform(get(URL + "/1/track"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.geometry").isEmpty())
                .andExpect(jsonPath("$.properties.times").isEmpty());
        verify(vessels).findTrack(1, NOW.minusSeconds(86_400), NOW);
    }

    @Test
    void onlyConfiguredOriginsMayCallTheApi() throws Exception {
        when(vessels.findLatest(any(), any())).thenReturn(List.of());

        mvc.perform(get(URL).header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get(URL).header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
    }
}
