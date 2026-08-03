package org.project.weather.filter;

import lombok.RequiredArgsConstructor;
import org.project.weather.model.Session;
import org.project.weather.service.SessionService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;


@Component("authenticationFilter")
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final SessionService sessionService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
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

        Optional<Session> sessionInDataBase = sessionService.getValidSession(request);

        if (sessionInDataBase.isEmpty()) {
            processAnonymousRequest(request, response, filterChain);
            return;
        }

        Session session = sessionInDataBase.get();

        if (session.isExpired()) {
            handleExpiredSession(session, request, response);
            return;
        }

        processAuthenticatedRequest(session, request, response, filterChain);
    }


    private void processAnonymousRequest(HttpServletRequest request,
                                         HttpServletResponse response,
                                         FilterChain filterChain) throws ServletException, IOException {

        if (request.getServletPath().startsWith("/sign-in") || request.getRequestURI().startsWith("/sign-up")) {
            filterChain.doFilter(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/sign-in");
    }

    private void handleExpiredSession(Session session,
                                      HttpServletRequest request,
                                      HttpServletResponse response) throws IOException {
        sessionService.deleteSession(session, response);
        response.sendRedirect(request.getContextPath() + "/sign-in");
    }

    private void processAuthenticatedRequest(Session session,
                                             HttpServletRequest request,
                                             HttpServletResponse response,
                                             FilterChain filterChain) throws IOException, ServletException {

        if (request.getServletPath().startsWith("/sign-in") || request.getRequestURI().startsWith("/sign-up")
        || request.getServletPath().equals("/")) {
            response.sendRedirect(request.getContextPath() + "/locations/index");
            return;
        }

        sessionService.updateSession(session, request, response);
        filterChain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}