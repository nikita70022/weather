package org.project.weather.weather.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.project.weather.user.dao.UserDAO;
import org.project.weather.weather.dto.LocationDTO;
import org.project.weather.weather.dto.api.LocationDTOResponse;
import org.project.weather.weather.dto.api.WeatherResponse;
import org.project.weather.weather.service.LocationService;
import org.project.weather.weather.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Controller
@RequestMapping("/locations")
@RequiredArgsConstructor
public class WeatherController {

    private final UserDAO userDAO;
    private final WeatherService weatherServiceImpl;
    private final LocationService locationServiceImpl;


    @GetMapping(value = "/index")
    public String getSearchLocation(HttpServletRequest request,
                                    Model model) throws JsonProcessingException {
        long id = (long) request.getAttribute("userId");
        String login = userDAO.getUser(id).getLogin();

        List<LocationDTO> locations = locationServiceImpl.getLocations(id);
        List<WeatherResponse> weatherResponse = weatherServiceImpl.findWeatherOfLocations(locations);

        model.addAttribute("login", login);
        model.addAttribute("locations", weatherResponse);
        return "/index";
    }


    @PostMapping(value = "/search")
    public String postSearchLocation(@RequestParam String name,
                                     HttpServletRequest request,
                                     Model model) throws JsonProcessingException {
        long id = (long) request.getAttribute("userId");
        String login = userDAO.getUser(id).getLogin();

        List<LocationDTOResponse> locationsAPI = weatherServiceImpl.findByLocationName(name);
        List<LocationDTO> locationsDB = locationServiceImpl.getLocations(id);
        locationsAPI.removeIf(locationsDB::contains);

        model.addAttribute("login", login);
        model.addAttribute("locations", locationsAPI);
        return "/search-results";
    }


    @PostMapping(value = "/add")
    public String postAddLocation(@ModelAttribute LocationDTO locationDTO,
                                  HttpServletRequest request) {
        long id = (long) request.getAttribute("userId");

        locationServiceImpl.addLocation(id, locationDTO);

        return "forward:/locations/search";
    }


    @PostMapping(value = "/delete")
    public String postDeleteLocation(@RequestParam("location_id") long locationId,
                                     HttpServletRequest request) {

        locationServiceImpl.deleteLocationFromUser(locationId, (long) request.getAttribute("userId"));

        return "redirect:/locations/index";
    }
}