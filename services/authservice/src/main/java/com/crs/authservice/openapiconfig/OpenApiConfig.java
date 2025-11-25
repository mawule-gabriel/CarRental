package com.crs.authservice.openapiconfig;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
       servers = {
               @Server(url ="https://8n35ms7t-8080.uks1.devtunnels.ms" )
       }
)
public class OpenApiConfig {
}
