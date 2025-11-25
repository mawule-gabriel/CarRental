package com.crs.carrentalservice.restclient;

import com.crs.carrentalservice.response.PromotionResponse;
import com.crs.carrentalservice.security.CustomAuthToken;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.springframework.http.HttpMethod.GET;

@RequiredArgsConstructor
@Service
public class UserManagementServiceClient {
    private final RestTemplate restTemplate;
    Logger logger = LoggerFactory.getLogger(UserManagementServiceClient.class);
    @Value("${app.user-service-url}")
    private String userManagementServiceUrl;

    public Optional<PromotionResponse> getPromotionInfo(Long outletId, @RequestParam BigDecimal bookingCost) {

        String url = UriComponentsBuilder.fromUriString(userManagementServiceUrl)
                .queryParam("bookingCost", bookingCost)
                .buildAndExpand(outletId)
                .toUriString();
        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<?> entity = new HttpEntity<>(headers);
            headers.setBearerAuth(getAccessToken());
            var promotionInfo = restTemplate.exchange(url, GET, entity, PromotionResponse.class);
            return Optional.ofNullable(promotionInfo.getBody());
        } catch (Exception e) {
            logger.error("error calling user management service {}", e.getMessage());
            return Optional.empty();
        }

    }


    private String getAccessToken() {
        CustomAuthToken authentication = (CustomAuthToken) SecurityContextHolder
                .getContext().getAuthentication();
        return authentication.getJwt().getTokenValue();
    }
}
