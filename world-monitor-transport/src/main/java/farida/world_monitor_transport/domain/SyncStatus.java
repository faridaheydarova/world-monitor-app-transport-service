package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Last synchronisation state for one source / sub-domain / sync type. */
@Entity
@Table(name = "sync_status")
@Getter
@Setter
@NoArgsConstructor
public class SyncStatus {

    @EmbeddedId
    private SyncStatusId id;

    @Column(name = "last_fetched_at")
    private Instant lastFetchedAt;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "last_success_at")
    private Instant lastSuccessAt;

    @Column(name = "status", nullable = false, length = 15)
    private String status;

    @Column(name = "consecutive_failures", nullable = false)
    private Integer consecutiveFailures;

    @Column(name = "last_error_at")
    private Instant lastErrorAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
