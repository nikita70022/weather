package org.project.weather.controller;

import lombok.RequiredArgsConstructor;
import org.project.weather.dto.auth.AuthenticatedUser;
import org.project.weather.dto.LocationDTO;
import org.project.weather.dto.api.LocationDTOResponse;
import org.project.weather.dto.api.WeatherResponse;
import org.project.weather.service.LocationService;
import org.project.weather.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/locations")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherServiceImpl;
    private final LocationService locationServiceImpl;


    @GetMapping(value = "/index")
    public String getSearchLocation(@RequestAttribute(value = "authenticatedUser") AuthenticatedUser authenticatedUser,
                                    Model model) {

        List<LocationDTO> locations = locationServiceImpl.getLocations(authenticatedUser.id());
        List<WeatherResponse> weatherResponse = weatherServiceImpl.findWeatherOfLocations(locations);

        model.addAttribute("login", authenticatedUser.login());
        model.addAttribute("locations", weatherResponse);
        return "/index";
    }


    @PostMapping(value = "/search")
    public String postSearchLocation(@RequestParam String name,
                                     @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser,
                                     Model model) {

        List<LocationDTOResponse> locationsAPI = weatherServiceImpl.findByLocationName(name);
        locationsAPI.forEach(LocationDTO::normalize);
        List<LocationDTO> locationsDB = locationServiceImpl.getLocations(authenticatedUser.id());
        locationsAPI.removeIf(locationsDB::contains);

        model.addAttribute("login", authenticatedUser.login());
        model.addAttribute("locations", locationsAPI);
        return "/search-results";
    }


    @PostMapping(value = "/add")
    public String postAddLocation(@ModelAttribute LocationDTO locationDTO,
                                  @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        locationServiceImpl.addLocation(authenticatedUser.id(), locationDTO);

        return "forward:/locations/search";
    }


    @PostMapping(value = "/delete")
    public String postDeleteLocation(@RequestParam("location_id") long locationId,
                                     @RequestAttribute("authenticatedUser") AuthenticatedUser authenticatedUser) {

        locationServiceImpl.deleteLocationFromUser(locationId, authenticatedUser.id());

        return "redirect:/locations/index";
    }
}