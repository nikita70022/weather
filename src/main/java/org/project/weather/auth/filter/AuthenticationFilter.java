package org.project.weather.auth.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.weather.auth.factory.MySessionFactory;
import org.project.weather.user.dao.SessionDAO;
import org.project.weather.user.model.Session;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;


@Component("authenticationFilter")
@Slf4j
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final SessionDAO sessionDAO;
    private final MySessionFactory mySessionFactory;


    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        log.info("this request is not filtered: {}", path);
        return path.startsWith("/error")
                || path.startsWith("/images/")
                || path.equals("/style.css")
                || path.endsWith(".css")
                || path.endsWith(".png");
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Cookie[] cookie = request.getCookies();
        if (cookie != null) {
            Optional<String> uuid = Arrays.stream(cookie)
                    .filter(c -> "sessionId".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst();

            if (uuid.isPresent()) {

                Optional<Session> optionalSession = sessionDAO.getSession(UUID.fromString(uuid.get()));

                log.info("Received session from the database");

                if (optionalSession.isPresent()) {
                    Session session = optionalSession.get();
                    if (session.getExpiresAt().before(Timestamp.valueOf(LocalDateTime.now()))) {
                        sessionDAO.deleteSession(session.getId());
                        response.addCookie(mySessionFactory.getClearedCookie());
                        response.sendRedirect(request.getContextPath() + "/sign-in");
                        log.info("The session has expired: {}", session);
                        return;
                    }

                    Instant expired = session.getExpiresAt().toInstant();
                    Instant now = Instant.now();
                    if (now.plusSeconds(1500).isBefore(expired)) {
                        if (request.getServletPath().startsWith("/sign-in") || request.getRequestURI().startsWith("/sign-up")) {
                            response.sendRedirect(request.getContextPath() + "/locations/index");
                            log.info("The session {} has created 5 mins ago and not expired, redirect to /locations/index", session);
                            return;
                        }

                        response.addCookie(mySessionFactory.getUpdatedCookie(session, now, expired));
                        request.setAttribute("userId", session.getUser().getId());
                        filterChain.doFilter(request, response);
                        log.info("The session {} has created 5 mins ago, redirect to /locations/index", session);
                        return;
                    }

                    if (request.getServletPath().startsWith("/sign-in") || request.getRequestURI().startsWith("/sign-up")) {
                        response.sendRedirect(request.getContextPath() + "/locations/index");
                        log.info("The session {} has not expired, redirect to /locations/index", session);
                        return;
                    }

                    Session updatedSession = sessionDAO.updateSession(session);
                    response.addCookie(mySessionFactory.getUpdatedCookie(updatedSession));
                    request.setAttribute("userId", updatedSession.getUser().getId());
                    filterChain.doFilter(request, response);
                    log.info("The session {} is updated", session);
                    return;
                }
            }
        }

        if (request.getServletPath().startsWith("/sign-in") || request.getRequestURI().startsWith("/sign-up")) {
            filterChain.doFilter(request, response);
            log.info("The session not exist, request to {}", request.getContextPath());
            return;
        }

        response.sendRedirect(request.getContextPath() + "/sign-in");
        log.info("The session not exist, redirect to /sign-in");
        return;
    }

    @Override
    public void destroy() {
    }
}