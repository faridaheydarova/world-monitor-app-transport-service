package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Composite key of vessel_positions: (mmsi, position_time). */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class VesselPositionId implements Serializable {

    /** Plain id instead of @ManyToOne: positions are written in bulk. */
    @Column(name = "mmsi", nullable = false)
    private Long mmsi;

    @Column(name = "position_time", nullable = false)
    private Instant positionTime;
}
