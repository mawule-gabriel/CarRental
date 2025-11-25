package com.crs.usermanagementservice.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${review-service.url}")
    private String reviewServiceUrl;
    private final ReactorLoadBalancerExchangeFilterFunction lbFunction;

    public WebClientConfig(ReactorLoadBalancerExchangeFilterFunction lbFunction) {
        this.lbFunction = lbFunction;
    }


    @Bean
    @LoadBalanced
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl(reviewServiceUrl)
                .filter(lbFunction)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
