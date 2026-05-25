package org.project.weather.weather.service;

import org.project.weather.weather.dto.LocationDTO;

import java.util.List;

public interface LocationService {
    void addLocation(long id, LocationDTO locationDTO);

    List<LocationDTO> getLocations(Long id);

    void deleteLocationFromUser(Long locationId, Long userId);
}