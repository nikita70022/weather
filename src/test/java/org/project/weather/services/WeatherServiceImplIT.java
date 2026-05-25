package org.project.weather.services;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.project.weather.config.TestConfig;
import org.project.weather.weather.dto.api.WeatherResponse;
import org.project.weather.weather.dto.api.LocationDTOResponse;
import org.project.weather.weather.dto.LocationDTO;

import org.project.weather.weather.service.Impl.WeatherServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertThrows;;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext
@ContextConfiguration(classes = {TestConfig.class})
public class WeatherServiceImplIT {

    private static SessionFactory sessionFactory;
    private final WeatherServiceImpl weatherServiceImpl;


    @Autowired
    public WeatherServiceImplIT(WeatherServiceImpl weatherServiceImpl, SessionFactory sessionFactory) {
        this.weatherServiceImpl = weatherServiceImpl;
        WeatherServiceImplIT.sessionFactory = sessionFactory;
    }

    @BeforeEach
    public void beforeEach() {
        ReflectionTestUtils.setField(
                weatherServiceImpl,
                "API_URL",
                "https://api.openweathermap.org"
        );
    }


    @AfterAll
    public static void afterAll() {
        org.hibernate.Session session = sessionFactory.openSession();
        session.beginTransaction();

        session.createNativeQuery("DROP ALL OBJECTS")
                .executeUpdate();

        session.getTransaction().commit();
        session.close();
    }


    @Transactional
    @Test
    public void givenName_whenResponseToAPI_thenReturnsListOfLocations() throws IOException, InterruptedException {
        LocationDTOResponse saintPetersburg = new LocationDTOResponse();
        saintPetersburg.setCountry("RU");
        saintPetersburg.setName("Saint Petersburg");
        saintPetersburg.setState("Saint Petersburg");
        saintPetersburg.setLongitude(new BigDecimal("30.32"));
        saintPetersburg.setLatitude(new BigDecimal("59.94"));

        List<LocationDTOResponse> openWeatherLocations = weatherServiceImpl.findByLocationName("saint-petersburg");

        assert openWeatherLocations.contains(saintPetersburg);
        assert openWeatherLocations.size() > 2;
    }


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPI_thenReturnsArrayDataOfLocation() throws IOException, InterruptedException {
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
    public void givenListOfLocations_whenResponseFromAPI_thenReturnsListOfWeatherResponse() throws IOException, InterruptedException {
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


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPIWith400Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        ReflectionTestUtils.setField(
                weatherServiceImpl,
                "API_URL",
                "http://localhost:8081"
        );

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/weather.*"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request")));

        assertThrows(ResponseStatusException.class, () -> weatherServiceImpl.findByLocationGeoCoords(location));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocation_whenResponseFromAPIWith500Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        ReflectionTestUtils.setField(
                weatherServiceImpl,
                "API_URL",
                "http://localhost:8081"
        );

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/weather.*"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request")));

        assertThrows(ResponseStatusException.class, () -> weatherServiceImpl.findByLocationGeoCoords(location));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocationName_whenResponseFromAPIWith400Status_thenReturnsException() {
        LocationDTO location = new LocationDTO();
        location.setLatitude(new BigDecimal("55.75"));
        location.setLongitude(new BigDecimal("37.62"));
        location.setName("Moscow");

        ReflectionTestUtils.setField(
                weatherServiceImpl,
                "API_URL",
                "http://localhost:8081"
        );

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/geo.*"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request")));

        assertThrows(ResponseStatusException.class, () -> weatherServiceImpl.findByLocationName("Moscow"));
        wireMockServer.stop();
    }


    @Transactional
    @Test
    public void givenLocationName_whenResponseFromAPIWith500Status_thenReturnsException() {
        ReflectionTestUtils.setField(
                weatherServiceImpl,
                "API_URL",
                "http://localhost:8081"
        );

        WireMockServer wireMockServer = new WireMockServer(8081);
        wireMockServer.start();
        configureFor("localhost", 8081);
        stubFor(get(urlMatching("/geo.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        assertThrows(ResponseStatusException.class, () -> weatherServiceImpl.findByLocationName("Moscow"));
        wireMockServer.stop();
    }
}