package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An archived (older) state of a TransportItem. */
@Entity
@Table(name = "transport_items_versions")
@Getter
@Setter
@NoArgsConstructor
public class TransportItemVersion extends TransportItemBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private TransportItem item;

    @Column(name = "archived_at", nullable = false)
    private Instant archivedAt;
}
