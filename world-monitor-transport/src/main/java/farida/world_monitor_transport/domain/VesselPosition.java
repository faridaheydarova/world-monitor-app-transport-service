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

    @Column(name = "geom", columnDefinition = "geometry(Point,4326)", insertable = false, updatable = false)
    @Setter(lombok.AccessLevel.NONE)
    private Point geom;

    @Column(name = "sog")
    private Double sog;

    @Column(name = "cog")
    private Double cog;

    @Column(name = "heading")
    private Integer heading;

    @Column(name = "nav_status")
    private Integer navStatus;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;
}
