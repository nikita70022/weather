package org.project.weather.service;

import org.project.weather.dto.auth.UserLoginRequestDTO;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;
import org.project.weather.dto.auth.UserResponseDTO;
import org.project.weather.exception.UserAlreadyExistsException;

import java.util.Optional;
import java.util.UUID;

public interface AuthenticationService {

    UserResponseDTO addUser(UserRegistrationRequestDTO userRegistrationRequestDTO) throws UserAlreadyExistsException;


    Optional<UUID> authenticate(UserLoginRequestDTO userLoginRequestDTO);

    void deleteSession(UUID uuid);
}