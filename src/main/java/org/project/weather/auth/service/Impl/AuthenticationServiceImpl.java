package org.project.weather.auth.service.Impl;


import lombok.RequiredArgsConstructor;
import org.project.weather.auth.dto.UserRequest;
import org.project.weather.auth.dto.UserResponse;
import org.project.weather.auth.service.AuthenticationService;
import org.project.weather.user.mapper.UserMapper;
import org.project.weather.user.dao.SessionDAO;
import org.project.weather.user.dao.UserDAO;
import org.project.weather.user.model.Session;
import org.project.weather.user.model.User;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserDAO userDAO;
    private final SessionDAO sessionDAO;
    private final UserMapper userMapper;

    public boolean existByLogin(String login) {
        return userDAO.searchUserByLogin(login) != null;
    }

    public UserResponse addUser(UserRequest userRequest) {
        User user = userMapper.toUser(userRequest);

        Session session = new Session();
        user.addSession(session);
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(10)));
        userDAO.saveUser(user);

        return userMapper.toUserResponse(user, session);
    }


    public Optional<Session> authenticate(UserRequest userRequest) {

        User user = userDAO.searchUserByLogin(userRequest.getLogin());

        if (user == null) {
            return Optional.empty();
        }

        String passwordInDb = user.getPassword();
        if (!BCrypt.checkpw(userRequest.getPassword(), passwordInDb)) {
            return Optional.empty();
        }

        Session session = new Session();
        session.setUser(user);
        sessionDAO.saveSession(session);

        return Optional.of(session);
    }

    public void deleteSession(UUID uuid) {
        sessionDAO.deleteSession(uuid);
    }
}