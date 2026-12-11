package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Composite key of sync_status: (source_id, sub_domain_id, sync_type). */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class SyncStatusId implements Serializable {

    @Column(name = "source_id", nullable = false)
    private Integer sourceId;

    @Column(name = "sub_domain_id", nullable = false)
    private Integer subDomainId;

    @Column(name = "sync_type", nullable = false, length = 30)
    private String syncType;
}
