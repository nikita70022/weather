package org.project.weather.service;

import java.math.BigDecimal;

public interface WeatherApiClient {
    String fetchCurrentWeather(BigDecimal lat, BigDecimal lon);
    String fetchLocationsByName(String name);
}