package farida.world_monitor_transport.api;

import static farida.world_monitor_transport.ingestion.common.Jdbc.ts;

import farida.world_monitor_transport.api.GeoJson.Feature;
import farida.world_monitor_transport.api.GeoJson.Geometry;
import farida.world_monitor_transport.api.VesselViews.MapVessel;
import farida.world_monitor_transport.api.VesselViews.Position;
import farida.world_monitor_transport.api.VesselViews.VesselDetails;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VesselQueryRepository {

    private final JdbcTemplate jdbc;

    public VesselQueryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Feature<MapVessel>> findLatest(BoundingBox area, Instant since) {
        return jdbc.query("""
                SELECT v.mmsi, v.name, v.ship_type, v.destination,
                       p.position_time, p.latitude, p.longitude, p.sog, p.cog, p.heading
                FROM vessels v
                JOIN LATERAL (
                    SELECT *
                    FROM vessel_positions vp
                    WHERE vp.mmsi = v.mmsi
                    ORDER BY vp.position_time DESC
                    LIMIT 1
                ) p ON TRUE
                WHERE p.position_time >= ?
                  AND p.longitude BETWEEN ? AND ?
                  AND p.latitude BETWEEN ? AND ?
                ORDER BY v.mmsi""",
                (rs, i) -> Feature.of(rs.getLong("mmsi"),
                        Geometry.point(rs.getDouble("longitude"), rs.getDouble("latitude")),
                        new MapVessel(rs.getLong("mmsi"), rs.getString("name"),
                                ShipCategory.of(rs.getObject("ship_type", Integer.class)),
                                rs.getString("destination"), instant(rs, "position_time"),
                                rs.getObject("sog", Double.class), rs.getObject("cog", Double.class),
                                rs.getObject("heading", Integer.class))),
                ts(since), area.minLon(), area.maxLon(), area.minLat(), area.maxLat());
    }

    public Optional<VesselDetails> findVessel(long mmsi) {
        return jdbc.query("""
                SELECT v.*, p.position_time, p.latitude, p.longitude, p.sog, p.cog, p.heading, p.nav_status
                FROM vessels v
                LEFT JOIN LATERAL (
                    SELECT *
                    FROM vessel_positions vp
                    WHERE vp.mmsi = v.mmsi
                    ORDER BY vp.position_time DESC
                    LIMIT 1
                ) p ON TRUE
                WHERE v.mmsi = ?""",
                (rs, i) -> {
                    Integer shipType = rs.getObject("ship_type", Integer.class);
                    return new VesselDetails(rs.getLong("mmsi"), rs.getObject("imo", Integer.class),
                            rs.getString("name"), rs.getString("call_sign"), shipType, ShipCategory.of(shipType),
                            rs.getString("destination"), instant(rs, "eta"), rs.getObject("draught_m", Double.class),
                            rs.getObject("length_m", Integer.class), rs.getObject("width_m", Integer.class),
                            instant(rs, "metadata_updated_at"),
                            rs.getObject("position_time") == null ? null : position(rs));
                },
                mmsi).stream().findFirst();
    }

    public boolean exists(long mmsi) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM vessels WHERE mmsi = ?)", Boolean.class, mmsi));
    }

    public List<Position> findTrack(long mmsi, Instant from, Instant to) {
        return jdbc.query("""
                SELECT position_time, latitude, longitude, sog, cog, heading, nav_status
                FROM vessel_positions
                WHERE mmsi = ? AND position_time BETWEEN ? AND ?
                ORDER BY position_time""",
                (rs, i) -> position(rs), mmsi, ts(from), ts(to));
    }

    private static Position position(ResultSet rs) throws SQLException {
        return new Position(instant(rs, "position_time"), rs.getDouble("latitude"), rs.getDouble("longitude"),
                rs.getObject("sog", Double.class), rs.getObject("cog", Double.class),
                rs.getObject("heading", Integer.class), rs.getObject("nav_status", Integer.class));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
