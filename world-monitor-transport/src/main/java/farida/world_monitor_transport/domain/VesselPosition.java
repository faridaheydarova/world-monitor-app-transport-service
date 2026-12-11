package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

/** One AIS position report of one vessel. */
@Entity
@Table(name = "vessel_positions")
@Getter
@Setter
@NoArgsConstructor
public class VesselPosition {

    @EmbeddedId
    private VesselPositionId id;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    /** Computed by PostgreSQL from latitude/longitude (generated column): read-only here. */
    @Column(name = "geom", columnDefinition = "geometry(Point,4326)", insertable = false, updatable = false)
    @Setter(lombok.AccessLevel.NONE)
    private Point geom;

    /** Speed over ground, knots. */
    @Column(name = "sog")
    private Double sog;

    /** Course over ground, degrees. */
    @Column(name = "cog")
    private Double cog;

    @Column(name = "heading")
    private Integer heading;

    @Column(name = "nav_status")
    private Integer navStatus;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;
}
