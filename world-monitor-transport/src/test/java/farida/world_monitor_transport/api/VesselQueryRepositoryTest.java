package farida.world_monitor_transport.api;

import static org.assertj.core.api.Assertions.assertThat;

import farida.world_monitor_transport.api.VesselViews.Position;
import farida.world_monitor_transport.api.VesselViews.VesselDetails;
import farida.world_monitor_transport.ingestion.common.ReferenceData;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.PositionRow;
import farida.world_monitor_transport.ingestion.digitraffic.VesselJdbcWriter;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "digitraffic.enabled=false")
@Transactional
class VesselQueryRepositoryTest {

    private static final Instant T = Instant.parse("2026-12-22T12:00:00Z");
    private static final BoundingBox PACIFIC = new BoundingBox(-160, -10, -150, 0);
    private static final long MOVING = 1;
    private static final long LEFT_AREA = 2;
    private static final long SILENT = 3;
    private static final long NO_POSITION = 4;

    @Autowired
    VesselQueryRepository repository;
    @Autowired
    VesselJdbcWriter writer;
    @Autowired
    ReferenceData referenceData;

    @BeforeEach
    void insertVessels() {
        writer.ensureVesselsExist(List.of(MOVING, LEFT_AREA, SILENT, NO_POSITION),
                referenceData.sourceId("Fintraffic Digitraffic"), T);
        writer.insertPositions(List.of(
                position(MOVING, T.minusSeconds(120), -155),
                position(MOVING, T.minusSeconds(60), -154),
                position(LEFT_AREA, T.minusSeconds(120), -151),
                position(LEFT_AREA, T.minusSeconds(60), -149),
                position(SILENT, T.minusSeconds(7200), -155)), T);
    }

    @Test
    void latestReturnsOnlyTheNewestPositionInsideTheArea() {
        var found = repository.findLatest(PACIFIC, T.minusSeconds(3600));

        assertThat(found).singleElement().satisfies(f -> {
            assertThat(f.id()).isEqualTo(MOVING);
            assertThat(f.geometry().coordinates()).isEqualTo(List.of(-154.0, -5.0));
            assertThat(f.properties().positionTime()).isEqualTo(T.minusSeconds(60));
            assertThat(f.properties().category()).isEqualTo(ShipCategory.UNKNOWN);
            assertThat(f.properties().heading()).isNull();
        });
    }

    @Test
    void trackIsOrderedAndLimitedToThePeriod() {
        assertThat(repository.findTrack(MOVING, T.minusSeconds(3600), T))
                .extracting(Position::longitude).containsExactly(-155.0, -154.0);
        assertThat(repository.findTrack(MOVING, T.minusSeconds(100), T)).hasSize(1);
    }

    @Test
    void detailsWorkWithAndWithoutAPosition() {
        assertThat(repository.findVessel(MOVING)).get()
                .extracting(v -> v.lastPosition().longitude()).isEqualTo(-154.0);
        assertThat(repository.findVessel(NO_POSITION)).get()
                .extracting(VesselDetails::lastPosition).isNull();
        assertThat(repository.findVessel(5)).isEmpty();
        assertThat(repository.exists(NO_POSITION)).isTrue();
        assertThat(repository.exists(5)).isFalse();
    }

    private static PositionRow position(long mmsi, Instant time, double longitude) {
        return new PositionRow(mmsi, time, -5.0, longitude, 10.0, 90.0, null, 0);
    }
}
