package farida.world_monitor_transport.ingestion.common;

import static farida.world_monitor_transport.ingestion.common.Jdbc.safeText;
import static farida.world_monitor_transport.ingestion.common.Jdbc.ts;

import java.sql.Types;
import java.time.Instant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SyncStatusRecorder {

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    private static final int MAX_ERROR_LENGTH = 1000;

    private final JdbcTemplate jdbc;

    public SyncStatusRecorder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void recordSuccess(int sourceId, int subDomainId, String syncType, Instant fetchedAt, Instant finishedAt) {
        jdbc.update("""
                INSERT INTO sync_status (source_id, sub_domain_id, sync_type, last_fetched_at, last_synced_at,
                                         last_success_at, status, consecutive_failures, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?)
                ON CONFLICT (source_id, sub_domain_id, sync_type) DO UPDATE SET
                    last_fetched_at      = EXCLUDED.last_fetched_at,
                    last_synced_at       = EXCLUDED.last_synced_at,
                    last_success_at      = EXCLUDED.last_success_at,
                    status               = EXCLUDED.status,
                    consecutive_failures = 0,
                    updated_at           = EXCLUDED.updated_at""",
                new Object[] {sourceId, subDomainId, syncType, ts(fetchedAt), ts(finishedAt), ts(finishedAt),
                        STATUS_SUCCESS, ts(finishedAt)},
                new int[] {Types.INTEGER, Types.INTEGER, Types.VARCHAR, Types.TIMESTAMP_WITH_TIMEZONE,
                        Types.TIMESTAMP_WITH_TIMEZONE, Types.TIMESTAMP_WITH_TIMEZONE, Types.VARCHAR,
                        Types.TIMESTAMP_WITH_TIMEZONE});
    }

    public void recordFailure(int sourceId, int subDomainId, String syncType, Instant failedAt, String error) {
        jdbc.update("""
                INSERT INTO sync_status (source_id, sub_domain_id, sync_type, status, consecutive_failures,
                                         last_error_at, last_error, updated_at)
                VALUES (?, ?, ?, ?, 1, ?, ?, ?)
                ON CONFLICT (source_id, sub_domain_id, sync_type) DO UPDATE SET
                    status               = EXCLUDED.status,
                    consecutive_failures = sync_status.consecutive_failures + 1,
                    last_error_at        = EXCLUDED.last_error_at,
                    last_error           = EXCLUDED.last_error,
                    updated_at           = EXCLUDED.updated_at""",
                new Object[] {sourceId, subDomainId, syncType, STATUS_FAILED, ts(failedAt),
                        safeText(error, MAX_ERROR_LENGTH), ts(failedAt)},
                new int[] {Types.INTEGER, Types.INTEGER, Types.VARCHAR, Types.VARCHAR,
                        Types.TIMESTAMP_WITH_TIMEZONE, Types.VARCHAR, Types.TIMESTAMP_WITH_TIMEZONE});
    }
}
