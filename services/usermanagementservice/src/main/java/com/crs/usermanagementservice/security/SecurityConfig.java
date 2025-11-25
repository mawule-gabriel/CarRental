package com.crs.usermanagementservice.security;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Profile;

import java.util.Arrays;
import java.util.List;

/**
 * Configures Spring Security for the application, including CORS settings,
 * JWT-based OAuth2 resource server authentication, and method-level security.
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${spring.security.oauth2.resource-server.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${spring.security.oauth2.resource-server.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Value("#{'${allowed.origins}'.split(',')}")
    private List<String> allowedOriginPatterns;

    @Getter
    private final String[] allowedEndpoints = {
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/v3/api-docs/swagger-config",
            "/user-service/swagger-ui/**",
            "/user-service/user-docs/**",
            "/api/1-docs/**",
            "/api/v1/management/company/outlets/{companyId}",
            "/api/v1/management/public/company/{companyId}",
            "/api/v1/management/public/companies",
            "/api/v1/management/companies/car-search",
            "/api/v1/management/outlets/{outletId}/location"
    };

    /**
     * Creates a load-balanced {@link RestTemplate} bean for use in inter-service communication.
     */
    @Bean("loadBalancedRestTemplate")
    @LoadBalanced
    public RestTemplate loadBalancedRestTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }


    /**
     * Configures CORS settings using allowed origins and HTTP headers.
     */
    @Profile("dev")

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowCredentials(true);
        corsConfiguration.setAllowedOriginPatterns(allowedOriginPatterns);
        corsConfiguration.setAllowedHeaders(Arrays.asList(HttpHeaders.ORIGIN,
                HttpHeaders.AUTHORIZATION, HttpHeaders.ACCEPT, HttpHeaders.CONTENT_TYPE
        ));

        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));

        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource =
                new UrlBasedCorsConfigurationSource();

        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);
        return urlBasedCorsConfigurationSource;
    }

    /**
     * Configures the security filter chain for the application.
     * <p>
     * This includes CORS support, authorization rules for Swagger endpoints,
     * and JWT-based OAuth2 resource server authentication.
     * </p>
     *
     * @param http the {@link HttpSecurity} object to configure
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(allowedEndpoints).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );
        return http.build();
    }


    /**
     * Creates a {@link JwtDecoder} bean that uses the JWK Set URI for decoding JWTs.
     * <p>
     * It also sets up validators to ensure the JWT's issuer matches the expected issuer URI
     * and validates the token's timestamp.
     * </p>
     *
     * @return a configured {@link JwtDecoder} instance
     */
    @Bean
    public JwtDecoder jwtDecoder() {

        RestTemplate restTemplate = loadBalancedRestTemplate(new RestTemplateBuilder());

        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withJwkSetUri(this.jwkSetUri)
                .restOperations(restTemplate)
                .build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(this.issuerUri);
        OAuth2TokenValidator<Jwt> withDefaultValidators = new DelegatingOAuth2TokenValidator<>(
                issuerValidator,
                new JwtTimestampValidator()
        );

        jwtDecoder.setJwtValidator(withDefaultValidators);

        return jwtDecoder;
    }

    /**
     * Provides a custom JWT authentication converter that converts JWTs into
     * {@link AbstractAuthenticationToken} instances.
     * <p>
     * This converter extracts user details and roles from the JWT claims to build the authentication object.
     * </p>
     *
     * @return a {@link Converter} that converts {@link Jwt} to {@link AbstractAuthenticationToken}
     */
    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        return new JwtAuthConverter();
    }

}
