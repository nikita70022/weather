package org.project.weather.exception;

public class WeatherClientException extends RuntimeException {
    public WeatherClientException(String message) {
        super(message);
    }
}