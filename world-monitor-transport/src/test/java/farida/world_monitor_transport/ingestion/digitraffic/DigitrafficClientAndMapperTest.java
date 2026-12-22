package farida.world_monitor_transport.ingestion.digitraffic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.PositionRow;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.Result;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.VesselRow;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficLocations;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficVesselMetadata;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class DigitrafficClientAndMapperTest {

    private static final String BASE = "https://meri.digitraffic.fi";

    private MockRestServiceServer server;
    private DigitrafficClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE)
                .defaultHeader("Digitraffic-User", "test/transport-service");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new DigitrafficClient(builder.build());
    }

    @Test
    void fetchesAndMapsVessels() throws IOException {
        server.expect(requestTo(BASE + DigitrafficClient.VESSELS_PATH))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Digitraffic-User", "test/transport-service"))
                .andRespond(withSuccess(fixture("vessels-sample.json"), MediaType.APPLICATION_JSON));

        List<DigitrafficVesselMetadata> raw = client.fetchVessels();
        Result<VesselRow> result = DigitrafficMapper.toVesselRows(raw);
        server.verify();

        assertThat(result.rejections()).isEmpty();
        Map<Long, VesselRow> byMmsi = result.rows().stream()
                .collect(Collectors.toMap(VesselRow::mmsi, Function.identity()));
        assertThat(byMmsi).hasSize(5);

        VesselRow perle = byMmsi.get(461001004L);
        assertThat(perle.name()).isEqualTo("PERLE");
        assertThat(perle.imo()).isEqualTo(9630028);
        assertThat(perle.destination()).isEqualTo("FOR ORDERS");
        assertThat(perle.draughtM()).isEqualTo(9.5);
        assertThat(perle.lengthM()).isEqualTo(300);
        assertThat(perle.widthM()).isEqualTo(46);
        assertThat(perle.eta()).isEqualTo(Instant.parse("2026-12-10T07:05:00Z"));

        VesselRow pilot = byMmsi.get(265030790L);
        assertThat(pilot.imo()).isNull();
        assertThat(pilot.eta()).isNull();
        assertThat(pilot.draughtM()).isEqualTo(1.6);
    }

    @Test
    void fetchesAndMapsPositions() throws IOException {
        server.expect(requestTo(BASE + DigitrafficClient.LOCATIONS_PATH))
                .andRespond(withSuccess(fixture("locations-sample.json"), MediaType.APPLICATION_JSON));

        DigitrafficLocations raw = client.fetchLocations();
        Result<PositionRow> result = DigitrafficMapper.toPositionRows(raw);
        server.verify();

        assertThat(raw.dataUpdatedTime()).isEqualTo("2026-12-11T11:44:56Z");
        assertThat(result.rejections()).isEmpty();
        Map<Long, PositionRow> byMmsi = result.rows().stream()
                .collect(Collectors.toMap(PositionRow::mmsi, Function.identity()));
        assertThat(byMmsi).hasSize(5);

        PositionRow ratnik = byMmsi.get(273253530L);
        assertThat(ratnik.latitude()).isEqualTo(60.515657);
        assertThat(ratnik.longitude()).isEqualTo(28.010665);
        assertThat(ratnik.sog()).isNull();
        assertThat(ratnik.cog()).isEqualTo(304.3);
        assertThat(ratnik.heading()).isNull();
        assertThat(ratnik.positionTime()).isEqualTo(Instant.ofEpochMilli(1796989490478L));

        assertThat(byMmsi.get(305036000L).sog()).isNull();
        PositionRow severniy = byMmsi.get(273432110L);
        assertThat(severniy.sog()).isNull();
        assertThat(severniy.cog()).isNull();
        assertThat(severniy.heading()).isEqualTo(88);
        assertThat(byMmsi.get(265030790L).sog()).isEqualTo(0.1);
    }

    @Test
    void rejectsPositionsWithoutUsableCoordinatesOrMmsi() {
        DigitrafficLocations raw = new DigitrafficLocations("2026-12-11T00:00:00Z", List.of(
                feature(230000001L, 181.0, 91.0, 1L),
                feature(0L, 25.0, 60.0, 1L),
                feature(230000002L, 25.0, 60.0, null),
                feature(230000003L, 25.0, 60.0, 1000L),
                feature(230000003L, 25.0, 60.0, 1000L)));

        Result<PositionRow> result = DigitrafficMapper.toPositionRows(raw);

        assertThat(result.rows()).extracting(PositionRow::mmsi).containsExactly(230000003L);
        assertThat(result.rejections()).hasSize(3);
    }

    private static DigitrafficLocations.Feature feature(Long mmsi, double lon, double lat, Long receivedAt) {
        return new DigitrafficLocations.Feature(mmsi,
                new DigitrafficLocations.Geometry("Point", List.of(lon, lat)),
                new DigitrafficLocations.Properties(mmsi, 10.0, 90.0, 0, 0, true, false, 90, 0, receivedAt));
    }

    private static String fixture(String name) throws IOException {
        try (InputStream in = DigitrafficClientAndMapperTest.class
                .getResourceAsStream("/fixtures/digitraffic/" + name)) {
            if (in == null) {
                throw new IllegalStateException("Missing fixture " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
