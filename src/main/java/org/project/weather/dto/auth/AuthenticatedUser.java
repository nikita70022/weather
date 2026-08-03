package org.project.weather.dto.auth;

public record AuthenticatedUser(
        long id,
        String login
) {}