package farida.world_monitor_transport.ingestion.digitraffic;

import farida.world_monitor_transport.ingestion.common.IngestionRejectionRecorder.Rejected;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficLocations;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficVesselMetadata;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DigitrafficMapper {

    static final int NAME_MAX = 120;
    static final int CALL_SIGN_MAX = 20;
    static final int DESTINATION_MAX = 120;

    private DigitrafficMapper() {
    }

    public record VesselRow(
            long mmsi,
            Integer imo,
            String name,
            String callSign,
            Integer shipType,
            String destination,
            Instant eta,
            Double draughtM,
            Integer lengthM,
            Integer widthM,
            Instant metadataUpdatedAt) {
    }

    public record PositionRow(
            long mmsi,
            Instant positionTime,
            double latitude,
            double longitude,
            Double sog,
            Double cog,
            Integer heading,
            Integer navStatus) {
    }

    public record Result<T>(List<T> rows, List<Rejected> rejections) {
    }

    public static Result<VesselRow> toVesselRows(List<DigitrafficVesselMetadata> vessels) {
        Map<Long, VesselRow> byMmsi = new LinkedHashMap<>();
        List<Rejected> rejections = new ArrayList<>();

        for (DigitrafficVesselMetadata v : vessels) {
            if (v == null) {
                continue;
            }
            if (!AisValues.isValidMmsi(v.mmsi())) {
                rejections.add(new Rejected(String.valueOf(v.mmsi()), "vessel metadata: invalid MMSI"));
                continue;
            }
            Instant updatedAt = v.timestamp() == null ? null : Instant.ofEpochMilli(v.timestamp());
            VesselRow row = new VesselRow(
                    v.mmsi(),
                    AisValues.imoOrNull(v.imo()),
                    AisValues.textOrNull(v.name(), NAME_MAX),
                    AisValues.textOrNull(v.callSign(), CALL_SIGN_MAX),
                    AisValues.shipTypeOrNull(v.shipType()),
                    AisValues.textOrNull(v.destination(), DESTINATION_MAX),
                    AisValues.decodeEta(v.eta(), updatedAt),
                    AisValues.draughtMetresOrNull(v.draught()),
                    AisValues.dimensionOrNull(v.referencePointA(), v.referencePointB()),
                    AisValues.dimensionOrNull(v.referencePointC(), v.referencePointD()),
                    updatedAt);
            byMmsi.merge(row.mmsi(), row, DigitrafficMapper::newer);
        }
        return new Result<>(new ArrayList<>(byMmsi.values()), rejections);
    }

    public static Result<PositionRow> toPositionRows(DigitrafficLocations locations) {
        Map<String, PositionRow> byKey = new LinkedHashMap<>();
        List<Rejected> rejections = new ArrayList<>();

        for (DigitrafficLocations.Feature f : locations.features()) {
            if (f == null) {
                continue;
            }
            DigitrafficLocations.Properties p = f.properties();
            Long mmsi = f.mmsi() != null ? f.mmsi() : (p != null ? p.mmsi() : null);
            String externalId = String.valueOf(mmsi);

            if (!AisValues.isValidMmsi(mmsi)) {
                rejections.add(new Rejected(externalId, "position: invalid MMSI"));
                continue;
            }
            if (p == null || p.timestampExternal() == null) {
                rejections.add(new Rejected(externalId, "position: missing timestamp"));
                continue;
            }
            Double lon = coordinate(f, 0);
            Double lat = coordinate(f, 1);
            if (!AisValues.isValidPosition(lat, lon)) {
                rejections.add(new Rejected(externalId, "position: missing or out-of-range coordinates"));
                continue;
            }

            PositionRow row = new PositionRow(
                    mmsi,
                    Instant.ofEpochMilli(p.timestampExternal()),
                    lat,
                    lon,
                    AisValues.speedOrNull(p.sog()),
                    AisValues.courseOrNull(p.cog()),
                    AisValues.headingOrNull(p.heading()),
                    p.navStat());
            byKey.putIfAbsent(row.mmsi() + "@" + row.positionTime(), row);
        }
        return new Result<>(new ArrayList<>(byKey.values()), rejections);
    }

    private static Double coordinate(DigitrafficLocations.Feature f, int index) {
        if (f.geometry() == null || f.geometry().coordinates() == null
                || f.geometry().coordinates().size() < 2) {
            return null;
        }
        return f.geometry().coordinates().get(index);
    }

    private static VesselRow newer(VesselRow a, VesselRow b) {
        if (a.metadataUpdatedAt() == null) {
            return b;
        }
        if (b.metadataUpdatedAt() == null) {
            return a;
        }
        return b.metadataUpdatedAt().isAfter(a.metadataUpdatedAt()) ? b : a;
    }
}
