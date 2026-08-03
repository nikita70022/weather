package org.project.weather.helper;

import lombok.extern.slf4j.Slf4j;
import org.project.weather.config.properties.SessionProperties;

import javax.servlet.http.Cookie;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class CookieHelper {

    private CookieHelper() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Optional<UUID> extractUUID(Cookie[] cookie) {
        try {
            return Arrays.stream(cookie).
                    filter(c -> "sessionId".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .map(UUID::fromString);
        } catch (IllegalArgumentException e) {
            log.info("Cookie can not be extract, because cookie was damaged");
            return Optional.empty();
        }
    }

    public static Cookie getUpdatedCookie(UUID uuid) {
        Cookie updatedCookie = new Cookie("sessionId", uuid.toString());
        updatedCookie.setHttpOnly(true);
        updatedCookie.setPath("/");
        updatedCookie.setMaxAge(SessionProperties.sessionLifetimeSeconds());
        updatedCookie.setSecure(false);

        return updatedCookie;
    }

    public static Cookie getClearedCookie() {
        Cookie clearedCookie = new Cookie("sessionId", "");
        clearedCookie.setHttpOnly(true);
        clearedCookie.setPath("/");
        clearedCookie.setMaxAge(0);
        clearedCookie.setSecure(false);

        return clearedCookie;
    }
}