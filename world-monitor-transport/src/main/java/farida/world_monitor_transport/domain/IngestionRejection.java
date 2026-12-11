package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A source record that ingestion refused to store, and why. */
@Entity
@Table(name = "ingestion_rejections")
@Getter
@Setter
@NoArgsConstructor
public class IngestionRejection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private MonitorService service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private Source source;

    /** Nullable: the sub-domain may be unknown when the record is rejected. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_domain_id")
    private SubDomain subDomain;

    @Column(name = "external_id", length = 150)
    private String externalId;

    @Column(name = "message", columnDefinition = "text")
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
