package farida.world_monitor_transport.ingestion.digitraffic;

import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "digitraffic", name = "enabled", havingValue = "true")
public class DigitrafficScheduler {

    private static final Logger log = LoggerFactory.getLogger(DigitrafficScheduler.class);

    private final DigitrafficSyncService syncService;
    private final VesselJdbcWriter writer;
    private final DigitrafficProperties properties;
    private final Clock clock;

    public DigitrafficScheduler(DigitrafficSyncService syncService, VesselJdbcWriter writer,
                                DigitrafficProperties properties, Clock clock) {
        this.syncService = syncService;
        this.writer = writer;
        this.properties = properties;
        this.clock = clock;
    }

    @Scheduled(initialDelayString = "PT10S", fixedDelayString = "${digitraffic.poll-interval}")
    void poll() {
        try {
            syncService.syncOnce();
        } catch (RuntimeException e) {
        }
    }

    @Scheduled(cron = "0 15 3 * * *", zone = "UTC")
    void purgeOldPositions() {
        Instant cutoff = clock.instant().minus(properties.retention());
        int deleted = writer.deletePositionsOlderThan(cutoff);
        log.info("Deleted {} vessel positions older than {}", deleted, cutoff);
    }
}
