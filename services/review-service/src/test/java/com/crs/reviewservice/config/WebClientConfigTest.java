package com.crs.reviewservice.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Timeout(10)
class WebClientConfigTest {

    private WebClientConfig webClientConfig;

    private WebClient.Builder mockBuilder;

    private WebClient mockWebClient;

    @BeforeEach
    void setUp() {
        webClientConfig = new WebClientConfig();
        mockBuilder = mock(WebClient.Builder.class);
        mockWebClient = mock(WebClient.class);
    }
    @ParameterizedTest
    @ValueSource(strings = {
            "http://localhost:8080",
            "",
            "https://booking-service.example.com"
    })
    void webClientShouldReturnConfiguredWebClientWithBaseUrl(String testUrl) {
        ReflectionTestUtils.setField(webClientConfig, "bookingServiceUrl", testUrl);
        try (MockedStatic<WebClient> mockedWebClient = mockStatic(WebClient.class)) {
            mockedWebClient.when(WebClient::builder).thenReturn(mockBuilder);
            when(mockBuilder.baseUrl(testUrl)).thenReturn(mockBuilder);
            when(mockBuilder.defaultHeader("Content-Type", "application/json")).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockWebClient);

            WebClient result = webClientConfig.webClient();

            assertThat(result, is(notNullValue()));
            assertThat(result, is(mockWebClient));
            verify(mockBuilder).baseUrl(testUrl);
            verify(mockBuilder).defaultHeader("Content-Type", "application/json");
            verify(mockBuilder).build();
        }
    }


    @Test
    void webClientShouldReturnConfiguredWebClientWithNullBaseUrl() {
        ReflectionTestUtils.setField(webClientConfig, "bookingServiceUrl", null);
        try (MockedStatic<WebClient> mockedWebClient = mockStatic(WebClient.class)) {
            mockedWebClient.when(WebClient::builder).thenReturn(mockBuilder);
            when(mockBuilder.baseUrl(null)).thenReturn(mockBuilder);
            when(mockBuilder.defaultHeader("Content-Type", "application/json")).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockWebClient);
            WebClient result = webClientConfig.webClient();
            assertThat(result, is(notNullValue()));
            assertThat(result, is(mockWebClient));
            verify(mockBuilder).baseUrl(null);
            verify(mockBuilder).defaultHeader("Content-Type", "application/json");
            verify(mockBuilder).build();
        }
    }

    @Test
    void webClientConfigShouldBeInstantiatable() {
        WebClientConfig config = new WebClientConfig();
        assertThat(config, is(notNullValue()));
    }
}
