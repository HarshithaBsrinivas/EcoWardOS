package org.ecowardos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ecoWardOsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EcoWardOS API")
                        .description("AI-Powered Urban Environmental Intelligence & Ward Management Platform API")
                        .version("0.1.0-phase1")
                        .contact(new Contact()
                                .name("EcoWardOS Engineering Team")
                                .url("https://github.com/EcoWardOS/EcoWardOS"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
