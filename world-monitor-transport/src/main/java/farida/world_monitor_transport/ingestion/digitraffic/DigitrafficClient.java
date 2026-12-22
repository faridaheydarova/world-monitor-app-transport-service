package farida.world_monitor_transport.ingestion.digitraffic;

import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficLocations;
import farida.world_monitor_transport.ingestion.digitraffic.dto.DigitrafficVesselMetadata;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DigitrafficClient {

    static final String LOCATIONS_PATH = "/api/ais/v1/locations";
    static final String VESSELS_PATH = "/api/ais/v1/vessels";

    private final RestClient restClient;

    public DigitrafficClient(@Qualifier("digitrafficRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public DigitrafficLocations fetchLocations() {
        DigitrafficLocations body = restClient.get()
                .uri(LOCATIONS_PATH)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(DigitrafficLocations.class);
        if (body == null || body.features() == null) {
            throw new IllegalStateException("Digitraffic returned an empty locations response");
        }
        return body;
    }

    public List<DigitrafficVesselMetadata> fetchVessels() {
        DigitrafficVesselMetadata[] body = restClient.get()
                .uri(VESSELS_PATH)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(DigitrafficVesselMetadata[].class);
        if (body == null) {
            throw new IllegalStateException("Digitraffic returned an empty vessels response");
        }
        return Arrays.asList(body);
    }
}
