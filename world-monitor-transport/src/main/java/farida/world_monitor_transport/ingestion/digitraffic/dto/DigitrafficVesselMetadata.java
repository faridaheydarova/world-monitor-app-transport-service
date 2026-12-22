package farida.world_monitor_transport.ingestion.digitraffic.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DigitrafficVesselMetadata(
        Long mmsi,
        String name,
        String callSign,
        Long imo,
        String destination,
        Integer draught,
        Integer eta,
        Integer shipType,
        Integer posType,
        Integer referencePointA,
        Integer referencePointB,
        Integer referencePointC,
        Integer referencePointD,
        Long timestamp) {
}
