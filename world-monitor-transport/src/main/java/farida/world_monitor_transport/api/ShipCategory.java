package farida.world_monitor_transport.api;

public enum ShipCategory {
    CARGO, TANKER, PASSENGER, FISHING, OTHER, UNKNOWN;

    public static ShipCategory of(Integer shipType) {
        if (shipType == null) {
            return UNKNOWN;
        }
        return switch (shipType / 10) {
            case 6 -> PASSENGER;
            case 7 -> CARGO;
            case 8 -> TANKER;
            default -> shipType == 30 ? FISHING : OTHER;
        };
    }
}
