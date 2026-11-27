package com.megamart.springboot.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WeatherService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> getTaunggyiWeather() {

        String url = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=20.7892"
                + "&longitude=97.0378"
                + "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,is_day"
                + "&timezone=auto";

        return restTemplate.getForObject(url, Map.class);
    }
}