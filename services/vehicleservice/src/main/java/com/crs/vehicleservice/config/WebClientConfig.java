package com.crs.vehicleservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration class for WebClient to interact with the review service.
 * This class sets up a WebClient bean with the base URL and default headers.
 * @author Edem
 */
@Configuration
public class WebClientConfig {

    @Value("${review-service.url}")
    private String reviewServiceUrl;

    @Value("${user-management-service.url}")
    private String userManagementServiceUrl;

    private final ReactorLoadBalancerExchangeFilterFunction lbFunction;

    public WebClientConfig(ReactorLoadBalancerExchangeFilterFunction lbFunction) {
        this.lbFunction = lbFunction;
    }

    @Bean
    public WebClient reviewServiceWebClient() {
        return WebClient.builder()
                .baseUrl(reviewServiceUrl)
                .filter(lbFunction)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Bean
    public WebClient userManagementWebClient() {
        return WebClient.builder()
                .baseUrl(userManagementServiceUrl)
                .filter(lbFunction)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
