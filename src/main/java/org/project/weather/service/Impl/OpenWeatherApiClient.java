package org.project.weather.service.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.weather.config.properties.WeatherProperties;
import org.project.weather.exception.WeatherClientException;
import org.project.weather.service.WeatherApiClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenWeatherApiClient implements WeatherApiClient {

    private final HttpClient httpClient;
    private final WeatherProperties weatherProperties;

    @Override
    public String fetchCurrentWeather(BigDecimal lat, BigDecimal lon) throws WeatherClientException {
        URI uri = UriComponentsBuilder.fromUriString(
                        weatherProperties.getBaseURL() + "/data/2.5/weather?")
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .queryParam("exclude", "current,minutely,hourly,daily,alerts")
                .queryParam("appid", weatherProperties.getAPIKey())
                .queryParam("units", "metric")
                .encode().build().toUri();

        log.info("URI request: " + uri);

        HttpRequest request = HttpRequest
                .newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new WeatherClientException(e.getMessage());
        }

        log.info("Status code of response " + response.statusCode());
        log.info("Response body of response " + response.body());

        int code = response.statusCode();
        statusCodeCheck(code);

        return response.body();
    }

    @Override
    public String fetchLocationsByName(String name) throws WeatherClientException {

        URI uri = UriComponentsBuilder.fromUriString(weatherProperties.getBaseURL() + "/geo/1.0/direct?")
                .queryParam("q", name)
                .queryParam("limit", 5)
                .queryParam("exclude", "current,minutely,hourly,daily,alerts")
                .queryParam("appid", weatherProperties.getAPIKey())
                .queryParam("units", "metric")
                .queryParam("lang", "en")
                .encode().build().toUri();

        log.info("URI request: {}", uri);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<String> response = null;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new WeatherClientException(e.getMessage());
        }

        log.info("Status code of response " + response.statusCode());
        log.info("Response body of response " + response.body());

        int code = response.statusCode();
        statusCodeCheck(code);

        return response.body();
    }

    private void statusCodeCheck(int code) {
        if (code >= 400 && code <= 499) {
            log.error("Incorrect request to OpenWeatherAPI");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect request to OpenWeatherAPI");
        }
        if (code >= 500) {
            log.error("Internal OpenWeatherAPI error");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal OpenWeatherAPI error");
        }
    }
}