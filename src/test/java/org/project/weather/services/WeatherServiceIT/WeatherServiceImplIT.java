package org.project.weather.services.WeatherServiceIT;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.weather.config.TestConfig;
import org.project.weather.dto.LocationDTO;
import org.project.weather.dto.api.LocationDTOResponse;
import org.project.weather.dto.api.WeatherResponse;
import org.project.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext
@ContextConfiguration(classes = {TestConfig.class})
public class WeatherServiceImplIT {

    private final WeatherService weatherServiceImpl;

    @Autowired
    public WeatherServiceImplIT(WeatherService weatherServiceImpl) {
        this.weatherServiceImpl = weatherServiceImpl;
    }


    @Test
    public void givenName_whenResponseToAPI_thenReturnsListOfLocations() {
        LocationDTOResponse saintPetersburg = new LocationDTOResponse();
        saintPetersburg.setCountry("RU");
        saintPetersburg.setName("Saint Petersburg");
        saintPetersburg.setState("Saint Petersburg");
        saintPetersburg.setLongitude(new BigDecimal("30.32"));
        saintPetersburg.setLatitude(new BigDecimal("59.94"));

        List<LocationDTOResponse> openWeatherLocations = weatherServiceImpl.findByLocationName("saint-petersburg");
        openWeatherLocations.forEach(LocationDTO::normalize);
        assert openWeatherLocations.contains(saintPetersburg);
        assert openWeatherLocations.size() > 2;
    }


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPI_thenReturnsArrayDataOfLocation() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        WeatherResponse weatherResponse = weatherServiceImpl.findByLocationGeoCoords(location);

        assert weatherResponse.coord().latitude().equals(new BigDecimal("55.75"));
        assert weatherResponse.coord().longitude().equals(new BigDecimal("37.62"));
        assert weatherResponse.name().equals("Moscow");
        assert weatherResponse.sys().country().equals("RU");
        assert weatherResponse.weather().getClass().isArray();
        assert weatherResponse.main().getClass().isRecord();
    }


    @Transactional
    @Test
    public void givenListOfLocations_whenResponseFromAPI_thenReturnsListOfWeatherResponse() {
        LocationDTO l1 = new LocationDTO();
        LocationDTO l2 = new LocationDTO();
        l1.setLatitude(new BigDecimal("55.75"));
        l1.setLongitude(new BigDecimal("37.62"));
        l2.setLatitude(new BigDecimal("59.94"));
        l2.setLongitude(new BigDecimal("30.32"));
        List<LocationDTO> l = new ArrayList<>();
        l.add(l1);
        l.add(l2);

        List<WeatherResponse> weatherResponseList = weatherServiceImpl.findWeatherOfLocations(l);

        assert weatherResponseList.size() == 2;
    }
}