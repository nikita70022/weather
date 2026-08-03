package org.project.weather.service.Impl;

import lombok.RequiredArgsConstructor;
import org.project.weather.dao.SessionDAO;
import org.project.weather.dto.auth.AuthenticatedUser;
import org.project.weather.helper.CookieHelper;
import org.project.weather.model.Session;
import org.project.weather.service.SessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final SessionDAO sessionDAO;

    @Transactional
    public void updateSession(Session session,
                              HttpServletRequest request,
                              HttpServletResponse response) {
        String login = sessionDAO.updateSession(session);
        response.addCookie(CookieHelper.getUpdatedCookie(session.getId()));
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(session.getUser().getId(), login);
        request.setAttribute("authenticatedUser", authenticatedUser);
    }

    @Transactional(readOnly = true)
    public Optional<Session> getValidSession(HttpServletRequest request) {

        Cookie[] cookie = request.getCookies();
        if (cookie != null) {
            Optional<UUID> uuid = CookieHelper.extractUUID(cookie);
            if (uuid.isPresent()) {
                return sessionDAO.getSession(uuid.get());
            }
        }

        return Optional.empty();
    }

    @Transactional
    public void deleteSession(Session session,
                              HttpServletResponse response) {
        sessionDAO.deleteSession(session.getId());
        response.addCookie(CookieHelper.getClearedCookie());
    }
}