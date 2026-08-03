package org.project.weather.service;

import org.project.weather.dto.LocationDTO;
import org.project.weather.dto.api.LocationDTOResponse;
import org.project.weather.dto.api.WeatherResponse;

import java.util.List;

public interface WeatherService {

    List<WeatherResponse> findWeatherOfLocations(List<LocationDTO> locationsDTO);

    WeatherResponse findByLocationGeoCoords(LocationDTO locationDTO);

    List<LocationDTOResponse> findByLocationName(String name);
}