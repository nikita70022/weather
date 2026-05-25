package org.project.weather.auth.service;

import org.project.weather.auth.dto.UserRequest;
import org.project.weather.auth.dto.UserResponse;
import org.project.weather.user.model.Session;

import java.util.Optional;
import java.util.UUID;

public interface AuthenticationService {

    boolean existByLogin(String login);

    UserResponse addUser(UserRequest userRequest);


    Optional<Session> authenticate(UserRequest userRequest);

    void deleteSession(UUID uuid);
}