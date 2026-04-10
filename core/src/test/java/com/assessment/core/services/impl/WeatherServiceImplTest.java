package com.assessment.core.services.impl;

import com.assessment.core.config.WeatherConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceImplTest {

    @Mock
    private WeatherConfig config;

    @Test
    void testGetForecastWithInvalidUrlThrowsException() {
        when(config.apiEndpoint()).thenReturn("httttp://fake-url.com/");
        when(config.apiKey()).thenReturn("dummy-key");

        WeatherServiceImpl service = new WeatherServiceImpl();

        assertThrows(Exception.class, () -> {
            service.getForecast("Madrid", config);
        });
    }
}