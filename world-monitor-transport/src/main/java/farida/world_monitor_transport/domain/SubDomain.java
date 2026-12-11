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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Row of the "sub_domains" table: an internal section of a service (MVP: chokepoints). */
@Entity
@Table(name = "sub_domains")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private MonitorService service;

    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
