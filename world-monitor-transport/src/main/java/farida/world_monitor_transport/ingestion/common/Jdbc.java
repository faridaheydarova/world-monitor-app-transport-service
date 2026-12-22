package farida.world_monitor_transport.ingestion.common;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class Jdbc {

    private Jdbc() {
    }

    public static OffsetDateTime ts(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }

    public static String safeText(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        String cleaned = text.replaceAll("\\p{Cntrl}", " ").trim();
        return cleaned.length() > maxLength ? cleaned.substring(0, maxLength) : cleaned;
    }

    public static int changedRows(int[] counts) {
        int total = 0;
        for (int c : counts) {
            if (c > 0) {
                total += c;
            }
        }
        return total;
    }
}
