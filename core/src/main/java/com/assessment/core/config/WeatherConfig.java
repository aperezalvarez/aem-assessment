package com.assessment.core.config;

import org.apache.sling.caconfig.annotation.Configuration;
import org.apache.sling.caconfig.annotation.Property;

@Configuration(label = "Weather Service Configuration", description = "Configuration for Weather API")
public @interface WeatherConfig {
    @Property(label = "API Key", description = "Secret key for the weather service")
    String apiKey() default "";

    @Property(label = "API Endpoint", description = "Base URL for the weather service")
    String apiEndpoint() default "https://goweather.xyz/weather/";
}