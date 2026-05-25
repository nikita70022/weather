package org.project.weather.weather.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.project.weather.weather.dto.LocationDTO;
import org.project.weather.weather.dto.api.LocationDTOResponse;
import org.project.weather.weather.dto.api.WeatherResponse;

import java.util.List;

public interface WeatherService {

    List<WeatherResponse> findWeatherOfLocations(List<LocationDTO> locationsDTO) throws JsonProcessingException;

    WeatherResponse findByLocationGeoCoords(LocationDTO locationDTO) throws JsonProcessingException;

    List<LocationDTOResponse> findByLocationName(String name) throws JsonProcessingException;
}