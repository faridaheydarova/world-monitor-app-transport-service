package farida.world_monitor_transport.ingestion.digitraffic;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public final class AisValues {

    static final double SOG_NOT_AVAILABLE_FROM = 102.2;
    static final double MAX_PLAUSIBLE_SOG_KNOTS = 50.0;
    static final int HEADING_NOT_AVAILABLE = 511;
    static final long MAX_MMSI = 999_999_999L;

    private AisValues() {
    }

    public static boolean isValidMmsi(Long mmsi) {
        return mmsi != null && mmsi > 0 && mmsi <= MAX_MMSI;
    }

    public static boolean isValidPosition(Double latitude, Double longitude) {
        return latitude != null && longitude != null
                && latitude >= -90 && latitude <= 90
                && longitude >= -180 && longitude <= 180;
    }

    public static Double speedOrNull(Double sog) {
        if (sog == null || sog < 0 || sog >= SOG_NOT_AVAILABLE_FROM || sog > MAX_PLAUSIBLE_SOG_KNOTS) {
            return null;
        }
        return sog;
    }

    public static Double courseOrNull(Double cog) {
        if (cog == null || cog < 0 || cog >= 360) {
            return null;
        }
        return cog;
    }

    public static Integer headingOrNull(Integer heading) {
        if (heading == null || heading < 0 || heading > 359) {
            return null;
        }
        return heading;
    }

    public static Double draughtMetresOrNull(Integer draughtTenths) {
        if (draughtTenths == null || draughtTenths <= 0) {
            return null;
        }
        return draughtTenths / 10.0;
    }

    public static Integer dimensionOrNull(Integer first, Integer second) {
        int sum = (first == null ? 0 : first) + (second == null ? 0 : second);
        return sum > 0 ? sum : null;
    }

    public static Integer imoOrNull(Long imo) {
        if (imo == null || imo < 1_000_000 || imo > 9_999_999) {
            return null;
        }
        return imo.intValue();
    }

    public static Integer shipTypeOrNull(Integer shipType) {
        if (shipType == null || shipType <= 0 || shipType > 255) {
            return null;
        }
        return shipType;
    }

    public static String textOrNull(String raw, int maxLength) {
        if (raw == null) {
            return null;
        }
        String cleaned = raw.replace('@', ' ')
                .replaceAll("\\p{Cntrl}", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        return cleaned.length() > maxLength ? cleaned.substring(0, maxLength) : cleaned;
    }

    public static Instant decodeEta(Integer raw, Instant reference) {
        if (raw == null || raw <= 0 || reference == null) {
            return null;
        }
        int month = (raw >> 16) & 0xF;
        int day = (raw >> 11) & 0x1F;
        int hour = (raw >> 6) & 0x1F;
        int minute = raw & 0x3F;
        if (month < 1 || month > 12 || day < 1 || hour > 23 || minute > 59) {
            return null;
        }

        ZonedDateTime ref = reference.atZone(ZoneOffset.UTC);
        Instant best = null;
        long bestDistance = Long.MAX_VALUE;
        for (int year = ref.getYear() - 1; year <= ref.getYear() + 1; year++) {
            Instant candidate = toInstantOrNull(year, month, day, hour, minute);
            if (candidate == null) {
                continue;
            }
            long distance = Math.abs(candidate.getEpochSecond() - reference.getEpochSecond());
            if (distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static Instant toInstantOrNull(int year, int month, int day, int hour, int minute) {
        try {
            return LocalDateTime.of(year, month, day, hour, minute).toInstant(ZoneOffset.UTC);
        } catch (java.time.DateTimeException e) {
            return null;
        }
    }
}
