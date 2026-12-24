package com.polleria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Pollería API")
                .version("v1")
                .description("""
                        Menu, customer accounts, orders and catalog administration.

                        Access uses a server-side session. Every POST and PUT must return the value of the \
                        `XSRF-TOKEN` cookie in the `X-XSRF-TOKEN` header. Errors are problem details (RFC 9457); \
                        invalid fields are listed in `errors`."""));
    }
}
