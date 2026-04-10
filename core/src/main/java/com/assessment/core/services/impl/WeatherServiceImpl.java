package com.assessment.core.services.impl;

import com.assessment.core.services.WeatherService;
import com.assessment.core.config.WeatherConfig;
import org.apache.commons.io.IOUtils;
import org.osgi.service.component.annotations.Component;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component(service = WeatherService.class)
public class WeatherServiceImpl implements WeatherService {

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION = 15 * 60 * 1000;

    @Override
    public String getForecast(String city, WeatherConfig config) throws Exception {
        long now = System.currentTimeMillis();
        if (cache.containsKey(city) && (now - cache.get(city).timestamp < CACHE_DURATION)) {
            return cache.get(city).data;
        }

        String fullUrl = String.format("%s%s?apikey=%s", config.apiEndpoint(), city, config.apiKey());
        HttpURLConnection connection = (HttpURLConnection) new URL(fullUrl).openConnection();
        
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(2000);
        connection.setReadTimeout(3000);

        if (connection.getResponseCode() != 200) {
            return "{}";
        }

        String result = IOUtils.toString(connection.getInputStream(), StandardCharsets.UTF_8);
        cache.put(city, new CacheEntry(result, now));
        return result;
    }

    private static class CacheEntry {
        String data;
        long timestamp;
        CacheEntry(String data, long timestamp) {
            this.data = data;
            this.timestamp = timestamp;
        }
    }
}