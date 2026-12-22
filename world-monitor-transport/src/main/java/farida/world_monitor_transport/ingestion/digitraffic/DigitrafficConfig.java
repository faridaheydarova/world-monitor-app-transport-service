package farida.world_monitor_transport.ingestion.digitraffic;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(DigitrafficProperties.class)
public class DigitrafficConfig {

    @Bean
    RestClient digitrafficRestClient(DigitrafficProperties props) {
        return digitrafficRestClient(RestClient.builder(), props);
    }

    static RestClient digitrafficRestClient(RestClient.Builder builder, DigitrafficProperties props) {
        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setDefaultConnectionConfig(ConnectionConfig.custom()
                                .setConnectTimeout(Timeout.of(props.connectTimeout()))
                                .setSocketTimeout(Timeout.of(props.readTimeout()))
                                .build())
                        .build())
                .disableRedirectHandling()
                .build();

        return builder
                .baseUrl(props.baseUrl().toString())
                .defaultHeader("Digitraffic-User", props.userHeader())
                .requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient))
                .build();
    }
}
