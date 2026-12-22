package farida.world_monitor_transport.ingestion.common;

import static farida.world_monitor_transport.ingestion.common.Jdbc.safeText;
import static farida.world_monitor_transport.ingestion.common.Jdbc.ts;

import java.sql.Types;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class IngestionRejectionRecorder {

    private static final int EXTERNAL_ID_MAX = 150;
    private static final int MESSAGE_MAX = 1000;

    private final JdbcTemplate jdbc;

    public IngestionRejectionRecorder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int record(int serviceId, int sourceId, Integer subDomainId,
                      List<Rejected> rejections, Instant now, int maxRows) {
        List<Object[]> args = rejections.stream()
                .limit(maxRows)
                .map(r -> new Object[] {serviceId, sourceId, subDomainId,
                        safeText(r.externalId(), EXTERNAL_ID_MAX), safeText(r.reason(), MESSAGE_MAX), ts(now)})
                .toList();
        if (args.isEmpty()) {
            return 0;
        }
        jdbc.batchUpdate("""
                INSERT INTO ingestion_rejections (service_id, source_id, sub_domain_id, external_id, message, created_at)
                VALUES (?, ?, ?, ?, ?, ?)""",
                args,
                new int[] {Types.INTEGER, Types.INTEGER, Types.INTEGER, Types.VARCHAR, Types.VARCHAR,
                        Types.TIMESTAMP_WITH_TIMEZONE});
        return args.size();
    }

    public record Rejected(String externalId, String reason) {
    }
}
