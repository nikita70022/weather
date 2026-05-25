package org.project.weather.auth.factory;

import org.project.weather.user.model.Session;
import org.springframework.stereotype.Component;

import javax.servlet.http.Cookie;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

@Component
public class MySessionFactory {

    public UUID deleteSession(Cookie[] cookie) {
        String uuid = Arrays.stream(cookie).
                filter(c -> "sessionId".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
        return UUID.fromString(uuid);
    }

    public Cookie getUpdatedCookie(Session session, Instant timeNow, Instant sessionExpired) {

        Cookie updatedCookie = new Cookie("sessionId", session.getId().toString());
        updatedCookie.setHttpOnly(true);
        updatedCookie.setPath("/");
        updatedCookie.setMaxAge((int) (sessionExpired.getEpochSecond() - timeNow.getEpochSecond()));
        updatedCookie.setSecure(false);

        return updatedCookie;
    }

    public Cookie getUpdatedCookie(Session updatedSession) {
        Cookie updatedCookie = new Cookie("sessionId", updatedSession.getId().toString());
        updatedCookie.setHttpOnly(true);
        updatedCookie.setPath("/");
        updatedCookie.setMaxAge(180);
        updatedCookie.setSecure(false);

        return updatedCookie;
    }

    public Cookie getClearedCookie() {
        Cookie clearedCookie = new Cookie("sessionId", "");
        clearedCookie.setHttpOnly(true);
        clearedCookie.setPath("/");
        clearedCookie.setMaxAge(0);
        clearedCookie.setSecure(false);

        return clearedCookie;
    }
}