package com.crs.carrentalservice.restclient;
import com.crs.carrentalservice.requests.VehicleRequest;
import com.crs.carrentalservice.security.CustomAuthToken;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

import static org.springframework.http.HttpMethod.GET;

@RequiredArgsConstructor
@Service
public class VehicleServiceClient {
    private final RestTemplate restTemplate;

    Logger logger = LoggerFactory.getLogger(VehicleServiceClient.class);
    @Value("${app.vehicle-service-url}")
    private String vehicleServiceUrl;

    public Optional<VehicleRequest> getVehicleInfo(Long vehicleId) {

        String url = UriComponentsBuilder.fromUriString(vehicleServiceUrl)
                .path("/carInfo/{carId}")
                .buildAndExpand(vehicleId)
                .toUriString();
        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<?> entity = new HttpEntity<>(headers);
            headers.setBearerAuth(getAccessToken());
            var vehicleInfo = restTemplate.exchange(url, GET, entity, VehicleRequest.class);
            return Optional.ofNullable(vehicleInfo.getBody());
        } catch (Exception e) {
            logger.error("error calling vehicle service {}", e.getMessage());
            return Optional.empty();
        }

    }


    private String getAccessToken() {
        CustomAuthToken authentication = (CustomAuthToken) SecurityContextHolder
                .getContext().getAuthentication();
        return authentication.getJwt().getTokenValue();
    }
}
