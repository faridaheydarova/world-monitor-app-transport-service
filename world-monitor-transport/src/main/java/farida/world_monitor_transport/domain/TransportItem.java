package farida.world_monitor_transport.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

/**
 * Current state of a transport object (MVP: a chokepoint such as the Suez Canal).
 * Daily metrics live in transport_daily_activity, not here.
 */
@Entity
@Table(name = "transport_items")
@NoArgsConstructor
public class TransportItem extends TransportItemBase {
}
