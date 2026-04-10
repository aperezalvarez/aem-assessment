package com.assessment.core.models;

import com.assessment.core.services.WeatherService;
import com.assessment.core.config.WeatherConfig;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.caconfig.ConfigurationBuilder;
import javax.annotation.PostConstruct;

@Model(adaptables = SlingHttpServletRequest.class)
public class WeatherModel {

    @Self
    private SlingHttpServletRequest request;

    @OSGiService
    private WeatherService weatherService;

    @ValueMapValue
    private String city;

    private String weatherJson;

    @PostConstruct
    protected void init() {
        String requestedCity = (city != null && !city.isEmpty()) ? city : "Bogota";
        
        Resource resource = request.getResource();
        WeatherConfig config = resource.adaptTo(ConfigurationBuilder.class).as(WeatherConfig.class);

        try {
            this.weatherJson = weatherService.getForecast(requestedCity, config);
        } catch (Exception e) {
            this.weatherJson = "{}";
        }
    }

    public String getWeatherJson() {
        return weatherJson;
    }
}