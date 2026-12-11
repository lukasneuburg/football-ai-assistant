package de.fussball.training.f2

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun f2TrainingOpenApi(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("F2 Training API")
                    .description("API für die Verwaltung von F2-Fußballtrainings")
                    .version("v1")
            )
}