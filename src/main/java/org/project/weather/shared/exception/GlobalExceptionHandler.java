package org.project.weather.shared.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

    @ExceptionHandler(Exception.class)
    public String allExceptionHandler(Exception e,
                                      HttpServletRequest request) {
        log.error("Unhandled error on {}: {}", request.getRequestURI(), e.getMessage());
        return "error";
    }

    @ExceptionHandler(WeatherException.class)
    public String weatherServiceException(Exception e, HttpServletRequest request) {
        log.error("WeatherService error on {}: {}", request.getRequestURI(), e.getMessage());
        return "error";
    }
}