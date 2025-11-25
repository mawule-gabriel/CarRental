package com.crsmicroservices.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class GatewayConfig {
    private static final String AUTH_SERVICE_URI = "lb://AUTH-SERVICE";
    private static final String USER_MANAGEMENT_SERVICE_URI = "lb://USER-MANAGEMENT-SERVICE";
    private static final String VEHICLE_SERVICE_URI = "lb://VEHICLE-SERVICE";
    private static final String REVIEW_SERVICE_URI = "lb://REVIEW-SERVICE";
    private static final String RENTAL_SERVICE_URI = "lb://CARRENTAL-SERVICE";
    private static final String REPLACEMENT = "v3/api-docs${segment}";

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowCredentials(true);
        corsConfiguration.setAllowedOriginPatterns(List.of(
                "https://auto-hive.site", // Production
                "http://localhost:*",     // Local dev
                "http://127.0.0.1:*",    // Local dev
                "https://*.uks1.devtunnels.ms" // Dev tunnels,
        ));
        corsConfiguration.setAllowedHeaders(Arrays.asList("*"));
        corsConfiguration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);

        return new CorsWebFilter(source);
    }

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth_service_routes", r -> r.path("/api/v1/auth/**", "/api/v1/account/employees", "/api/v1/uploads/generate-url")
                        .uri(AUTH_SERVICE_URI))

                .route("user_management_service_routes", r -> r.path("/api/v1/management/**")
                        .uri(USER_MANAGEMENT_SERVICE_URI))

                .route("vehicle_service_routes", r -> r.path("/api/cars/**", "/api/maintenance/**")
                        .uri(VEHICLE_SERVICE_URI))

                .route("review_service_routes", r -> r.path("/api/reviews/**")
                        .uri(REVIEW_SERVICE_URI))


                .route("auth-api-docs", r -> r.path("/v3/api-docs/auth/**")
                        .filters(f -> f.rewritePath("/v3/api-docs/auth(?<segment>/?.*)", REPLACEMENT))
                        .uri(AUTH_SERVICE_URI))

                .route("user-management-api-docs", r -> r.path("/v3/api-docs/user-management/**")
                        .filters(f -> f.rewritePath("/v3/api-docs/user-management(?<segment>/?.*)", REPLACEMENT))
                        .uri(USER_MANAGEMENT_SERVICE_URI))

                .route("vehicle-api-docs", r -> r.path("/v3/api-docs/vehicle/**")
                        .filters(f -> f.rewritePath("/v3/api-docs/vehicle(?<segment>/?.*)", REPLACEMENT))
                        .uri(VEHICLE_SERVICE_URI))

                .route("review-api-docs", r -> r.path("/v3/api-docs/review/**")
                        .filters(f -> f.rewritePath("/v3/api-docs/review(?<segment>/?.*)", REPLACEMENT))
                        .uri(REVIEW_SERVICE_URI))

                .route("rental-booking-api-docs", r -> r.path("/v3/api-docs/booking/**")
                        .filters(f -> f.rewritePath("/v3/api-docs/booking(?<segment>/?.*)", REPLACEMENT))
                        .uri(RENTAL_SERVICE_URI))
                .route("rental_service_route", r -> r.path("api/v1/bookings/**")
                .uri(RENTAL_SERVICE_URI))

                .route("rental_service_route", r -> r.path("api/v1/payment/**")
                .uri(RENTAL_SERVICE_URI))
                .build();
    }
}
