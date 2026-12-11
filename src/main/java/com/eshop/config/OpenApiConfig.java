package com.eshop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eShopOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-Shop API")
                        .description("API REST du projet E-Shop QA Case Study. "
                                + "Consultez les regles metier dans le README avant de rediger les cas de test.")
                        .version("1.0.0"));
    }
}
