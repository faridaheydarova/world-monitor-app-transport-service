package farida.world_monitor_transport.api;

import farida.world_monitor_transport.api.GeoJson.Feature;
import farida.world_monitor_transport.api.GeoJson.FeatureCollection;
import farida.world_monitor_transport.api.GeoJson.Geometry;
import farida.world_monitor_transport.api.VesselViews.MapVessel;
import farida.world_monitor_transport.api.VesselViews.Position;
import farida.world_monitor_transport.api.VesselViews.TrackInfo;
import farida.world_monitor_transport.api.VesselViews.VesselDetails;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/vessels")
public class VesselController {

    static final String ATTRIBUTION = "Source: Fintraffic / digitraffic.fi, license CC 4.0 BY";

    private static final long MAX_MMSI = 999_999_999;
    private static final Duration DEFAULT_TRACK = Duration.ofHours(24);
    private static final Duration MAX_TRACK = Duration.ofDays(7);

    private final VesselQueryRepository vessels;
    private final Clock clock;

    public VesselController(VesselQueryRepository vessels, Clock clock) {
        this.vessels = vessels;
        this.clock = clock;
    }

    @Operation(summary = "Bütün gəmilərin son mövqeyi")
    @GetMapping(produces = GeoJson.MEDIA_TYPE)
    public FeatureCollection<MapVessel> latestPositions(
            @RequestParam(required = false) String bbox,
            @RequestParam(defaultValue = "60") @Min(1) @Max(10_080) int maxAgeMinutes) {
        Instant since = clock.instant().minus(Duration.ofMinutes(maxAgeMinutes));
        return FeatureCollection.of(ATTRIBUTION, vessels.findLatest(BoundingBox.parse(bbox), since));
    }

    @Operation(summary = "Bir gəminin məlumatı")
    @GetMapping("/{mmsi}")
    public VesselDetails vessel(@PathVariable @Min(1) @Max(MAX_MMSI) long mmsi) {
        return vessels.findVessel(mmsi).orElseThrow(() -> notFound(mmsi));
    }

    @Operation(summary = "Gəminin keçdiyi yol")
    @GetMapping(path = "/{mmsi}/track", produces = GeoJson.MEDIA_TYPE)
    public Feature<TrackInfo> track(
            @PathVariable @Min(1) @Max(MAX_MMSI) long mmsi,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        Instant end = to != null ? to : clock.instant();
        Instant start = from != null ? from : end.minus(DEFAULT_TRACK);
        if (!start.isBefore(end) || Duration.between(start, end).compareTo(MAX_TRACK) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "from must be before to, and the period at most 7 days");
        }
        if (!vessels.exists(mmsi)) {
            throw notFound(mmsi);
        }
        List<Position> points = vessels.findTrack(mmsi, start, end);
        return Feature.of(mmsi,
                Geometry.path(points.stream().map(p -> List.of(p.longitude(), p.latitude())).toList()),
                new TrackInfo(mmsi, start, end,
                        points.stream().map(Position::time).toList(),
                        points.stream().map(Position::speedKnots).toList()));
    }

    private static ResponseStatusException notFound(long mmsi) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Vessel " + mmsi + " is not known");
    }
}
