package org.project.weather.service.Impl;


import lombok.RequiredArgsConstructor;
import org.project.weather.dao.SessionDAO;
import org.project.weather.dao.UserDAO;
import org.project.weather.dto.auth.UserLoginRequestDTO;
import org.project.weather.dto.auth.UserRegistrationRequestDTO;
import org.project.weather.dto.auth.UserResponseDTO;
import org.project.weather.exception.UserAlreadyExistsException;
import org.project.weather.mapper.UserMapper;
import org.project.weather.model.Session;
import org.project.weather.model.User;
import org.project.weather.service.AuthenticationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserDAO userDAO;
    private final SessionDAO sessionDAO;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO addUser(UserRegistrationRequestDTO userRegistrationRequestDTO) throws UserAlreadyExistsException {

        if (userDAO.searchUserByLogin(userRegistrationRequestDTO.getLogin()) != null) {
            throw new UserAlreadyExistsException("User already exist");
        }

        User user = userMapper.toUser(userRegistrationRequestDTO);

        Session session = new Session();
        user.addSession(session);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDAO.saveUser(user);

        return userMapper.toUserResponse(user, session);
    }

    @Transactional
    public Optional<UUID> authenticate(UserLoginRequestDTO userLoginRequestDTO) {

        User user = userDAO.searchUserByLogin(userLoginRequestDTO.getLogin());

        if (user == null) {
            return Optional.empty();
        }

        String passwordInDb = user.getPassword();
        if (!passwordEncoder.matches(userLoginRequestDTO.getPassword(), passwordInDb)) {
            return Optional.empty();
        }

        Session session = new Session();
        session.setUser(user);
        sessionDAO.saveSession(session);

        return Optional.ofNullable(session.getId());
    }

    @Transactional
    public void deleteSession(UUID uuid) {
        sessionDAO.deleteSession(uuid);
    }
}