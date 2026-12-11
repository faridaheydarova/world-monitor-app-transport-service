package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One day of traffic for one chokepoint and one vessel type. */
@Entity
@Table(name = "transport_daily_activity")
@Getter
@Setter
@NoArgsConstructor
public class TransportDailyActivity {

    @EmbeddedId
    private TransportDailyActivityId id;

    /** Number of vessels that passed (PortWatch n_*). */
    @Column(name = "calls")
    private Integer calls;

    /** Their total capacity in tonnes (PortWatch capacity_*). */
    @Column(name = "capacity_dwt")
    private Double capacityDwt;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;
}
