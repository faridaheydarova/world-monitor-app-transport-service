package farida.world_monitor_transport.ingestion.digitraffic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "digitraffic")
public record DigitrafficProperties(
        boolean enabled,
        @NotNull URI baseUrl,
        @NotBlank String userHeader,
        @NotNull Duration pollInterval,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout,
        @NotNull Duration retention) {

    public DigitrafficProperties {
        if (baseUrl != null && !"https".equalsIgnoreCase(baseUrl.getScheme())) {
            throw new IllegalArgumentException("digitraffic.base-url must use https: " + baseUrl);
        }
    }
}
