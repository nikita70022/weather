package org.project.weather.config.properties;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@PropertySource(value = "classpath:application.properties", encoding = "UTF-8")
@RequiredArgsConstructor
public class WeatherProperties {

    private final Environment env;

    public String getAPIKey() {
        return env.getRequiredProperty("weather.api.key");
    }

    public String getBaseURL() {
        return env.getRequiredProperty("weather.api.url");
    }
}