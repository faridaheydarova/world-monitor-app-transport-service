package farida.world_monitor_transport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

/**
 * The 20 columns shared by transport_items (current state) and
 * transport_items_versions (archived states).
 */
@MappedSuperclass
@Getter
@Setter
public abstract class TransportItemBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id of the object at the source, e.g. PortWatch "chokepoint1". */
    @Column(name = "external_id", nullable = false, length = 150)
    private String externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private Source source;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sub_domain_id", nullable = false)
    private SubDomain subDomain;

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_mode", nullable = false, length = 20)
    private TransportMode transportMode;

    @Column(name = "title", length = 500)
    private String title;

    @Column(name = "occurred_at")
    private Instant occurredAt;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;

    @Column(name = "source_updated_at")
    private Instant sourceUpdatedAt;

    @Column(name = "first_seen_at", nullable = false)
    private Instant firstSeenAt;

    /** Hash of the source payload: a new version is archived only when it changes. */
    @Column(name = "payload_hash", length = 128)
    private String payloadHash;

    /** Data version number (1, 2, ...). Not a JPA @Version optimistic lock. */
    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    /** ISO2 country code; DB type is char(2), so Hibernate must be told it is CHAR. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "geom", columnDefinition = "geometry(Point,4326)")
    private Point geom;

    @Column(name = "area_geom", columnDefinition = "geometry(Geometry,4326)")
    private Geometry areaGeom;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
