package com.assessment.core.services;

import com.assessment.core.config.WeatherConfig;

public interface WeatherService {

    String getForecast(String city, WeatherConfig config) throws Exception;
}

