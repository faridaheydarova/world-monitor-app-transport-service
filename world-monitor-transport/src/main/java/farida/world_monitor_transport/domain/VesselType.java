package farida.world_monitor_transport.domain;

/**
 * The five base vessel types reported by PortWatch (see ck_daily_activity_vessel_type).
 * Aggregates (n_cargo, n_total) are not stored: they are computed with SUM in queries.
 */
public enum VesselType {
    CONTAINER,
    DRY_BULK,
    GENERAL_CARGO,
    ROLL_ON_ROLL_OFF,
    TANKER
}
