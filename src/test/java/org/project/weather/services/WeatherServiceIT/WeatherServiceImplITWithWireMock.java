package org.project.weather.services.WeatherServiceIT;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.weather.config.TestConfig;
import org.project.weather.dto.LocationDTO;
import org.project.weather.exception.WeatherServiceException;
import org.project.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertThrows;


@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties",
        properties = "weather.api.url=http://localhost:8081")
@DirtiesContext
@ContextConfiguration(classes = {TestConfig.class})
public class WeatherServiceImplITWithWireMock {

    private final WeatherService weatherServiceImpl;

    @Autowired
    public WeatherServiceImplITWithWireMock(WeatherService weatherServiceImpl) {
        this.weatherServiceImpl = weatherServiceImpl;
    }


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPIWith400Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/weather.*"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request")));

        assertThrows(WeatherServiceException.class, () -> weatherServiceImpl.findByLocationGeoCoords(location));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPIWith500Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/geo.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Bad Request")));

        assertThrows(WeatherServiceException.class, () -> weatherServiceImpl.findByLocationGeoCoords(location));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocationName_whenResponseFromAPIWith400Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/geo.*"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request")));

        assertThrows(WeatherServiceException.class, () -> weatherServiceImpl.findByLocationName("Moscow"));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocationName_whenResponseFromAPIWith500Status_thenReturnsException() {

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/geo.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        assertThrows(WeatherServiceException.class, () -> weatherServiceImpl.findByLocationName("Moscow"));
        wireMockServer.stop();
    }
}