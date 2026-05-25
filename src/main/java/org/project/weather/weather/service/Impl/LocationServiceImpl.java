package org.project.weather.weather.service.Impl;

import lombok.RequiredArgsConstructor;
import org.project.weather.user.dao.LocationDAO;
import org.project.weather.user.dao.UserDAO;
import org.project.weather.user.mapper.LocationMapper;
import org.project.weather.user.model.Location;
import org.project.weather.user.model.User;
import org.project.weather.weather.dto.LocationDTO;
import org.project.weather.weather.service.LocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final UserDAO userDAO;
    private final LocationDAO locationDAO;
    private final LocationMapper locationMapper;

    @Transactional
    public void addLocation(long id, LocationDTO locationDTO) {
        Location location = locationMapper.fromDTO(locationDTO);

        Location locationInDB = locationDAO.searchByLocation(location);
        User user = userDAO.load(id);
        if (locationInDB == null) {
            locationDAO.addLocation(location);
            user.addLocation(location);
            return;
        }

        user.addLocation(locationInDB);
    }

    public List<LocationDTO> getLocations(Long id) {
        return locationMapper.toDTOList(locationDAO.getLocations(id));
    }

    @Transactional
    public void deleteLocationFromUser(Long locationId, Long userId) {
        User user = userDAO.load(userId);
        Location location = locationDAO.load(locationId);

        user.deleteLocation(location);
    }

}