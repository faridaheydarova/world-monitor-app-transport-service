package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vessels")
@Getter
@Setter
@NoArgsConstructor
public class Vessel {

    @Id
    @Column(name = "mmsi")
    private Long mmsi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private Source source;

    @Column(name = "imo")
    private Integer imo;

    @Column(name = "name", length = 120)
    private String name;

    @Column(name = "call_sign", length = 20)
    private String callSign;

    @Column(name = "ship_type")
    private Integer shipType;

    @Column(name = "destination", length = 120)
    private String destination;

    @Column(name = "eta")
    private Instant eta;

    @Column(name = "draught_m")
    private Double draughtM;

    @Column(name = "length_m")
    private Integer lengthM;

    @Column(name = "width_m")
    private Integer widthM;

    @Column(name = "metadata_updated_at")
    private Instant metadataUpdatedAt;

    @Column(name = "first_seen_at", nullable = false)
    private Instant firstSeenAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
