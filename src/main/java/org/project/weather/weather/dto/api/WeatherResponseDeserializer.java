package org.project.weather.weather.dto.api;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class WeatherResponseDeserializer extends JsonDeserializer<WeatherResponse> {

    @Override
    public WeatherResponse deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {

        ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
        JsonNode root = mapper.readTree(jsonParser);

        long id = (long) deserializationContext.getAttribute("id");
        String name = (String) deserializationContext.getAttribute("name");

        WeatherResponse.Coord coord = mapper.treeToValue(root.path("coord"), WeatherResponse.Coord.class);
        WeatherResponse.Sys sys = mapper.treeToValue(root.path("sys"), WeatherResponse.Sys.class);
        WeatherResponse.Main main = mapper.treeToValue(root.path("main"), WeatherResponse.Main.class);
        WeatherResponse.Weather[] weather = root.path("weather").isArray()
                ? mapper.treeToValue(root.path("weather"), WeatherResponse.Weather[].class)
                : new WeatherResponse.Weather[0];

        return new WeatherResponse(
                id,
                coord,
                weather,
                sys,
                main,
                name
        );
    }
}