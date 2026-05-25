package org.project.weather.user.dao;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.project.weather.user.model.Session;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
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


    public Session updateSession(Session session) {
        session.setExpiresAt(Timestamp.valueOf(LocalDateTime.now().plusMinutes(30)));
        sessionFactory.getCurrentSession().saveOrUpdate(session);
        return session;
    }


    public void deleteSession(UUID uuid) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM Session s WHERE s.id = :uuid")
                .setParameter("uuid", uuid)
                .executeUpdate();
    }
}