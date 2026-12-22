package farida.world_monitor_transport.ingestion.digitraffic;

import static farida.world_monitor_transport.ingestion.common.Jdbc.changedRows;
import static farida.world_monitor_transport.ingestion.common.Jdbc.ts;

import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.PositionRow;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.VesselRow;
import java.sql.Types;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VesselJdbcWriter {

    private static final int TSTZ = Types.TIMESTAMP_WITH_TIMEZONE;

    private final JdbcTemplate jdbc;

    public VesselJdbcWriter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int upsertVessels(List<VesselRow> rows, int sourceId, Instant now) {
        if (rows.isEmpty()) {
            return 0;
        }
        List<Object[]> args = rows.stream()
                .map(r -> new Object[] {r.mmsi(), sourceId, r.imo(), r.name(), r.callSign(), r.shipType(),
                        r.destination(), ts(r.eta()), r.draughtM(), r.lengthM(), r.widthM(),
                        ts(r.metadataUpdatedAt()), ts(now), ts(now)})
                .toList();
        int[] counts = jdbc.batchUpdate("""
                INSERT INTO vessels (mmsi, source_id, imo, name, call_sign, ship_type, destination, eta,
                                     draught_m, length_m, width_m, metadata_updated_at, first_seen_at, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (mmsi) DO UPDATE SET
                    imo                 = EXCLUDED.imo,
                    name                = EXCLUDED.name,
                    call_sign           = EXCLUDED.call_sign,
                    ship_type           = EXCLUDED.ship_type,
                    destination         = EXCLUDED.destination,
                    eta                 = EXCLUDED.eta,
                    draught_m           = EXCLUDED.draught_m,
                    length_m            = EXCLUDED.length_m,
                    width_m             = EXCLUDED.width_m,
                    metadata_updated_at = EXCLUDED.metadata_updated_at,
                    updated_at          = EXCLUDED.created_at
                WHERE vessels.metadata_updated_at IS NULL
                   OR EXCLUDED.metadata_updated_at > vessels.metadata_updated_at""",
                args,
                new int[] {Types.BIGINT, Types.INTEGER, Types.INTEGER, Types.VARCHAR, Types.VARCHAR, Types.INTEGER,
                        Types.VARCHAR, TSTZ, Types.DOUBLE, Types.INTEGER, Types.INTEGER, TSTZ, TSTZ, TSTZ});
        return changedRows(counts);
    }

    public int ensureVesselsExist(Collection<Long> mmsis, int sourceId, Instant now) {
        if (mmsis.isEmpty()) {
            return 0;
        }
        List<Object[]> args = mmsis.stream()
                .map(mmsi -> new Object[] {mmsi, sourceId, ts(now), ts(now)})
                .toList();
        int[] counts = jdbc.batchUpdate("""
                INSERT INTO vessels (mmsi, source_id, first_seen_at, created_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (mmsi) DO NOTHING""",
                args,
                new int[] {Types.BIGINT, Types.INTEGER, TSTZ, TSTZ});
        return changedRows(counts);
    }

    public int insertPositions(List<PositionRow> rows, Instant now) {
        if (rows.isEmpty()) {
            return 0;
        }
        List<Object[]> args = rows.stream()
                .map(r -> new Object[] {r.mmsi(), ts(r.positionTime()), r.latitude(), r.longitude(),
                        r.sog(), r.cog(), r.heading(), r.navStatus(), ts(now)})
                .toList();
        int[] counts = jdbc.batchUpdate("""
                INSERT INTO vessel_positions (mmsi, position_time, latitude, longitude, sog, cog, heading,
                                              nav_status, ingested_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (mmsi, position_time) DO NOTHING""",
                args,
                new int[] {Types.BIGINT, TSTZ, Types.DOUBLE, Types.DOUBLE, Types.DOUBLE, Types.DOUBLE,
                        Types.INTEGER, Types.INTEGER, TSTZ});
        return changedRows(counts);
    }

    public int deletePositionsOlderThan(Instant cutoff) {
        return jdbc.update("DELETE FROM vessel_positions WHERE position_time < ?",
                new Object[] {ts(cutoff)}, new int[] {TSTZ});
    }
}
