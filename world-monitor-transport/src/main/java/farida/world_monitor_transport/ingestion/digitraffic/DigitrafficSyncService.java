package farida.world_monitor_transport.ingestion.digitraffic;

import farida.world_monitor_transport.ingestion.common.IngestionRejectionRecorder;
import farida.world_monitor_transport.ingestion.common.IngestionRejectionRecorder.Rejected;
import farida.world_monitor_transport.ingestion.common.ReferenceData;
import farida.world_monitor_transport.ingestion.common.SyncStatusRecorder;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.PositionRow;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.Result;
import farida.world_monitor_transport.ingestion.digitraffic.DigitrafficMapper.VesselRow;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficLocations;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficVesselMetadata;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class DigitrafficSyncService {

    static final String SERVICE = "transport";
    static final String SOURCE = "Fintraffic Digitraffic";
    static final String SUB_DOMAIN = "vessels";
    static final String SYNC_TYPE = "AIS_LIVE";
    static final int MAX_REJECTIONS_PER_RUN = 100;

    private static final Logger log = LoggerFactory.getLogger(DigitrafficSyncService.class);

    private final DigitrafficClient client;
    private final VesselJdbcWriter writer;
    private final ReferenceData referenceData;
    private final SyncStatusRecorder syncStatus;
    private final IngestionRejectionRecorder rejections;
    private final TransactionTemplate tx;
    private final Clock clock;

    public DigitrafficSyncService(DigitrafficClient client, VesselJdbcWriter writer, ReferenceData referenceData,
                                  SyncStatusRecorder syncStatus, IngestionRejectionRecorder rejections,
                                  TransactionTemplate tx, Clock clock) {
        this.client = client;
        this.writer = writer;
        this.referenceData = referenceData;
        this.syncStatus = syncStatus;
        this.rejections = rejections;
        this.tx = tx;
        this.clock = clock;
    }

    public record SyncResult(int vesselsReceived, int vesselsChanged, int positionsReceived,
                             int positionsInserted, int rejected) {
    }

    public SyncResult syncOnce() {
        int serviceId = referenceData.serviceId(SERVICE);
        int sourceId = referenceData.sourceId(SOURCE);
        int subDomainId = referenceData.subDomainId(SERVICE, SUB_DOMAIN);

        try {
            List<DigitrafficVesselMetadata> vessels = client.fetchVessels();
            DigitrafficLocations locations = client.fetchLocations();
            Instant fetchedAt = clock.instant();

            Result<VesselRow> vesselRows = DigitrafficMapper.toVesselRows(vessels);
            Result<PositionRow> positionRows = DigitrafficMapper.toPositionRows(locations);
            List<Rejected> rejected = new ArrayList<>(vesselRows.rejections());
            rejected.addAll(positionRows.rejections());

            SyncResult result = tx.execute(status -> {
                int vesselsChanged = writer.upsertVessels(vesselRows.rows(), sourceId, fetchedAt);
                writer.ensureVesselsExist(
                        positionRows.rows().stream().map(PositionRow::mmsi).distinct().toList(), sourceId, fetchedAt);
                int positionsInserted = writer.insertPositions(positionRows.rows(), fetchedAt);
                rejections.record(serviceId, sourceId, subDomainId, rejected, fetchedAt, MAX_REJECTIONS_PER_RUN);
                syncStatus.recordSuccess(sourceId, subDomainId, SYNC_TYPE, fetchedAt, clock.instant());
                return new SyncResult(vesselRows.rows().size(), vesselsChanged,
                        positionRows.rows().size(), positionsInserted, rejected.size());
            });

            log.info("Digitraffic sync: {} vessels ({} changed), {} positions ({} new), {} rejected",
                    result.vesselsReceived(), result.vesselsChanged(), result.positionsReceived(),
                    result.positionsInserted(), result.rejected());
            return result;
        } catch (RuntimeException e) {
            log.warn("Digitraffic sync failed: {}", e.toString());
            syncStatus.recordFailure(sourceId, subDomainId, SYNC_TYPE, clock.instant(), e.toString());
            throw e;
        }
    }
}
