package org.project.weather.dao;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.project.weather.config.properties.SessionProperties;
import org.project.weather.model.Session;
import org.springframework.stereotype.Component;

import javax.persistence.EntityNotFoundException;
import javax.persistence.NoResultException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SessionDAO {

    private final SessionFactory sessionFactory;

    public void saveSession(Session session) {
        sessionFactory.getCurrentSession().save(session);
    }


    public Optional<Session> getSession(UUID uuid) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Session WHERE id = :uuid", Session.class)
                .setParameter("uuid", uuid)
                .uniqueResultOptional();
    }


//    public Session updateSession(Session session) {
//        session.setExpiresAt(Timestamp.valueOf(LocalDateTime.now().plusSeconds(SessionProperties.sessionLifetimeSeconds())));
//        sessionFactory.getCurrentSession().saveOrUpdate(session);
//        return session;
//    }

    public String updateSession(Session session) {
        String sql = """
                UPDATE Sessions
                SET expires_at = :newExpires_at
                FROM users
                WHERE sessions.id = :sessionId
                    AND  sessions.user_id = :userId
                RETURNING users.login;
                """;
        String login = null;
        try {
            login = sessionFactory.getCurrentSession().createNativeQuery(sql)
                    .setParameter("newExpires_at",
                            Timestamp.valueOf(LocalDateTime.now().plusSeconds(SessionProperties.sessionLifetimeSeconds())))
                    .setParameter("sessionId", session.getId())
                    .setParameter("userId", session.getUser().getId())
                    .getSingleResult().toString();
        } catch (NoResultException e) {
            throw new EntityNotFoundException(String.format("Entity with session_id=%s and user_id=%d  not found",
                    session.getId().toString(), session.getUser().getId()));
        }


        return login;
    }


    public void deleteSession(UUID uuid) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM Session s WHERE s.id = :uuid")
                .setParameter("uuid", uuid)
                .executeUpdate();
    }

    public void deleteExpiredSessions() {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM Session s WHERE s.expiresAt <= :now")
                .setParameter("now", Timestamp.valueOf(LocalDateTime.now()))
                .executeUpdate();
    }
}