package farida.world_monitor_transport.domain;

/**
 * Kind of transport. Stored as text (see ck_transport_items_mode).
 * Only MARITIME is used for now.
 */
public enum TransportMode {
    MARITIME,
    AIR,
    RAIL,
    ROAD
}
