package farida.world_monitor_transport.api;

import java.time.Instant;
import java.util.List;

public final class VesselViews {

    private VesselViews() {
    }

    public record MapVessel(long mmsi, String name, ShipCategory category, String destination,
                            Instant positionTime, Double speedKnots, Double course, Integer heading) {
    }

    public record VesselDetails(long mmsi, Integer imo, String name, String callSign, Integer shipType,
                                ShipCategory category, String destination, Instant eta, Double draughtMetres,
                                Integer lengthMetres, Integer widthMetres, Instant metadataUpdatedAt,
                                Position lastPosition) {
    }

    public record Position(Instant time, double latitude, double longitude, Double speedKnots,
                           Double course, Integer heading, Integer navStatus) {
    }

    public record TrackInfo(long mmsi, Instant from, Instant to, List<Instant> times, List<Double> speedsKnots) {
    }
}
