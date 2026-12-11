package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Composite key of transport_daily_activity: (item_id, activity_date, vessel_type). */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class TransportDailyActivityId implements Serializable {

    /** Plain id instead of @ManyToOne: bulk loads should not build a TransportItem per row. */
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "vessel_type", nullable = false, length = 30)
    private VesselType vesselType;
}
