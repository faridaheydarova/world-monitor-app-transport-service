package farida.world_monitor_transport.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Transport Service API")
                .version("v1")
                .description("Baltik dənizindəki gəmilərin canlı mövqeləri. Data: Fintraffic / digitraffic.fi, CC BY 4.0"));
    }
}