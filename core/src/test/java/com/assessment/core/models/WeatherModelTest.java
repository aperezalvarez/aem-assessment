package com.assessment.core.models;

import com.assessment.core.services.WeatherService;
import com.assessment.core.config.WeatherConfig;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.caconfig.ConfigurationBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherModelTest {

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private Resource resource;

    @Mock
    private ConfigurationBuilder configurationBuilder;

    @Mock
    private WeatherConfig config;

    @Mock
    private WeatherService weatherService;

    @InjectMocks
    private WeatherModel weatherModel;

    @BeforeEach
    void setUp() throws Exception {
        when(request.getResource()).thenReturn(resource);
        when(resource.adaptTo(ConfigurationBuilder.class)).thenReturn(configurationBuilder);
        when(configurationBuilder.as(WeatherConfig.class)).thenReturn(config);
        
        Field cityField = WeatherModel.class.getDeclaredField("city");
        cityField.setAccessible(true);
        cityField.set(weatherModel, "Bogota");
    }

    @Test
    void testInitSuccess() throws Exception {
        String expectedJson = "{\"temperature\":\"20°C\"}";
        when(weatherService.getForecast(anyString(), any(WeatherConfig.class))).thenReturn(expectedJson);

        weatherModel.init();
        assertEquals(expectedJson, weatherModel.getWeatherJson());
    }

    @Test
    void testInitFallbackOnError() throws Exception {
        when(weatherService.getForecast(anyString(), any(WeatherConfig.class))).thenThrow(new RuntimeException("API Down"));

        weatherModel.init();
        assertEquals("{}", weatherModel.getWeatherJson());
    }
}