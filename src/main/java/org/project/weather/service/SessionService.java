package org.project.weather.service;

import org.project.weather.model.Session;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Optional;

public interface SessionService {
    void deleteSession(Session session,
                       HttpServletResponse response);

    void updateSession(Session session,
                       HttpServletRequest request,
                       HttpServletResponse response);

    Optional<Session> getValidSession(HttpServletRequest request);
}