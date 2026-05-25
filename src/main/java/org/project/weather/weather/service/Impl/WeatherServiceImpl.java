package org.project.weather.weather.service.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.project.weather.weather.dto.LocationDTO;
import org.project.weather.weather.dto.api.LocationDTOResponse;
import org.project.weather.weather.dto.api.WeatherResponse;
import org.project.weather.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WeatherServiceImpl implements WeatherService {

    private final String API_KEY;
    private final String API_URL;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;


    @Autowired
    public WeatherServiceImpl(Environment env,
                              ObjectMapper objectMapper) {
        this.API_KEY = env.getRequiredProperty("weather.api.key");
        this.API_URL = env.getRequiredProperty("weather.api.url");
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = objectMapper;
    }


    public List<WeatherResponse> findWeatherOfLocations(List<LocationDTO> locationsDTO) throws JsonProcessingException {

        if (locationsDTO == null || locationsDTO.isEmpty()) {
            return new ArrayList<>();
        }

        List<WeatherResponse> result = new ArrayList<>();
        for (LocationDTO location : locationsDTO) {
            WeatherResponse weatherResponse = findByLocationGeoCoords(location);
            result.add(weatherResponse);
        }

        return result;
    }


    public WeatherResponse findByLocationGeoCoords(LocationDTO locationDTO) throws JsonProcessingException {
        URI uri = UriComponentsBuilder.fromUriString(
                        API_URL + "/data/2.5/weather?")
                .queryParam("lat", locationDTO.getLatitude())
                .queryParam("lon", locationDTO.getLongitude())
                .queryParam("exclude", "current,minutely,hourly,daily,alerts")
                .queryParam("appid", API_KEY)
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
        } catch (Exception e) {
            throw new RuntimeException(Thread.currentThread().getStackTrace()[1].getMethodName(), e);
        }

        log.info("Status code of response " + response.statusCode());
        log.info("Response body of response " + response.body());

        int code = response.statusCode();
        statusCodeCheck(code);

        return objectMapper
                .readerFor(WeatherResponse.class)
                .withAttribute("id", locationDTO.getId())
                .withAttribute("name", locationDTO.getName())
                .readValue(response.body());
    }

    public List<LocationDTOResponse> findByLocationName(String name) throws JsonProcessingException {

        URI uri = UriComponentsBuilder.fromUriString(API_URL + "/geo/1.0/direct?")
                .queryParam("q", name)
                .queryParam("limit", 5)
                .queryParam("exclude", "current,minutely,hourly,daily,alerts")
                .queryParam("appid", API_KEY)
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
        } catch (Exception e) {
            throw new RuntimeException(Thread.currentThread().getStackTrace()[1].getMethodName(), e);
        }

        log.info("Status code of response " + response.statusCode());
        log.info("Response body of response " + response.body());

        int code = response.statusCode();
        statusCodeCheck(code);

        return objectMapper.readValue(response.body(),
                new TypeReference<List<LocationDTOResponse>>() {
                });
    }

    private void statusCodeCheck(int code) {
        String methodName = Thread.currentThread().getStackTrace()[2].getMethodName();
        if (code >= 400 && code <= 499) {
            log.error("Incorrect request to OpenWeatherAPI, method name: {}", methodName);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect request to OpenWeatherAPI");
        }
        if (code >= 500) {
            log.error("Internal OpenWeatherAPI error, method name: {}", methodName);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Internal OpenWeatherAPI error");
        }
    }
}