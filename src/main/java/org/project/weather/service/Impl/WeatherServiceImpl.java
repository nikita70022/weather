package org.project.weather.service.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.weather.dto.LocationDTO;
import org.project.weather.dto.api.LocationDTOResponse;
import org.project.weather.dto.api.WeatherResponse;
import org.project.weather.exception.WeatherClientException;
import org.project.weather.exception.WeatherServiceException;
import org.project.weather.service.WeatherApiClient;
import org.project.weather.service.WeatherService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherServiceImpl implements WeatherService {

    private final WeatherApiClient client;
    private final ObjectMapper objectMapper;


    public List<WeatherResponse> findWeatherOfLocations(List<LocationDTO> locationsDTO) {

        List<WeatherResponse> result = new ArrayList<>();
        if (locationsDTO == null || locationsDTO.isEmpty()) {
            return result;
        }

        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<CompletableFuture<WeatherResponse>> futureTasks = locationsDTO.stream()
                .map(
                        location -> CompletableFuture.supplyAsync(
                                        () -> findByLocationGeoCoords(location), executor)
                                .orTimeout(30, TimeUnit.SECONDS)
                                .exceptionally(ex -> {
                                    log.error("API client error", ex);
                                    throw new WeatherServiceException(ex.getMessage());
                                })
                )
                .toList();
        CompletableFuture.allOf(futureTasks.toArray(new CompletableFuture[0])).join();
        futureTasks.stream().map(CompletableFuture::join).forEach(result::add);


        return result;
    }


    public WeatherResponse findByLocationGeoCoords(LocationDTO location) {

        try {
            String responseBody = client.fetchCurrentWeather(location.getLatitude(), location.getLongitude());

            return objectMapper
                    .readerFor(WeatherResponse.class)
                    .withAttribute("id", location.getId())
                    .withAttribute("name", location.getName())
                    .readValue(responseBody);
        } catch (JsonProcessingException | WeatherClientException | ResponseStatusException e) {
            throw new WeatherServiceException(e.getMessage());
        }
    }

    public List<LocationDTOResponse> findByLocationName(String name) {
        try {
            String responseBody = client.fetchLocationsByName(name);

            return objectMapper.readValue(responseBody,
                    new TypeReference<List<LocationDTOResponse>>() {
                    });
        } catch (JsonProcessingException | WeatherClientException | ResponseStatusException e) {
            throw new WeatherServiceException(e.getMessage());
        }
    }
}