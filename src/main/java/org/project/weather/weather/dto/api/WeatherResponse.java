package org.project.weather.weather.dto.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.math.BigDecimal;

@JsonDeserialize(using = WeatherResponseDeserializer.class)
@JsonIgnoreProperties(value = {"name"}, ignoreUnknown = true)
public record WeatherResponse(

        long id,
        Coord coord,
        Weather[] weather,
        Sys sys,
        Main main,
        String name) {

    public record Coord(
            @JsonProperty("lon")
            BigDecimal longitude,
            @JsonProperty("lat")
            BigDecimal latitude
    ) {
    }

    @JsonIgnoreProperties({"description"})
    public record Weather(
            int id,
            String main,
            String icon
    ) {
    }

    @JsonIgnoreProperties({"type", "id", "sunrise", "sunset"})
    public record Sys(
            String country
    ) {
    }

    @JsonIgnoreProperties({"temp_min", "temp_max", "pressure", "sea_level", "grnd_level"})
    public record Main(
            double temp,
            @JsonProperty("feels_like")
            double feelsLike,
            int humidity
    ) {
    }
}