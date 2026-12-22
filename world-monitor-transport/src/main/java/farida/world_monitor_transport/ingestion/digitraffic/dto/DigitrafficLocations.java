package farida.world_monitor_transport.ingestion.digitraffic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DigitrafficLocations(
        String dataUpdatedTime,
        List<Feature> features) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Feature(Long mmsi, Geometry geometry, Properties properties) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Geometry(String type, List<Double> coordinates) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Properties(
            Long mmsi,
            Double sog,
            Double cog,
            Integer navStat,
            Integer rot,
            Boolean posAcc,
            Boolean raim,
            Integer heading,
            Integer timestamp,
            Long timestampExternal) {
    }
}
