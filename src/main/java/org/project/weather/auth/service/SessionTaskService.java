package org.project.weather.auth.service;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SessionTaskService {

    private final SessionFactory sessionFactory;

    @Transactional
    @Scheduled(fixedRateString = "PT5M")
    public void cleanUp() {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM Session s WHERE s.expiresAt <= :now")
                .setParameter("now", Timestamp.valueOf(LocalDateTime.now()))
                .executeUpdate();
    }
}