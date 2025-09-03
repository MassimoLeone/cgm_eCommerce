package de.cgm.ecommerce.config;

import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public GroupedOpenApi api() {
        return GroupedOpenApi.builder()
                             .group("v1")
                             .pathsToMatch("/api/**")
                             .addOpenApiCustomizer(openApi -> openApi.setInfo(new Info().title("Ecommerce API").version("v1")))
                             .build();
    }
}
