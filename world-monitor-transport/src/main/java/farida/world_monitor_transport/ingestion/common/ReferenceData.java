package farida.world_monitor_transport.ingestion.common;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReferenceData {

    private final JdbcTemplate jdbc;
    private final Map<String, Integer> cache = new ConcurrentHashMap<>();

    public ReferenceData(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int serviceId(String serviceName) {
        return cache.computeIfAbsent("service:" + serviceName,
                k -> queryId("SELECT id FROM services WHERE name = ?", serviceName));
    }

    public int sourceId(String sourceName) {
        return cache.computeIfAbsent("source:" + sourceName,
                k -> queryId("SELECT id FROM sources WHERE name = ?", sourceName));
    }

    public int subDomainId(String serviceName, String subDomainName) {
        return cache.computeIfAbsent("subdomain:" + serviceName + "/" + subDomainName,
                k -> queryId("""
                        SELECT sd.id
                        FROM sub_domains sd
                        JOIN services s ON s.id = sd.service_id
                        WHERE s.name = ? AND sd.name = ?""", serviceName, subDomainName));
    }

    private int queryId(String sql, Object... args) {
        List<Integer> ids = jdbc.queryForList(sql, Integer.class, args);
        if (ids.isEmpty()) {
            throw new IllegalStateException("Reference data missing (check the Liquibase seed): " + List.of(args));
        }
        return ids.getFirst();
    }
}
