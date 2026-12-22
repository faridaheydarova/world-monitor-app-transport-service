package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class VesselPositionId implements Serializable {

    @Column(name = "mmsi", nullable = false)
    private Long mmsi;

    @Column(name = "position_time", nullable = false)
    private Instant positionTime;
}
