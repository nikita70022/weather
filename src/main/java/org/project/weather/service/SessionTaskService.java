package org.project.weather.service;

import lombok.RequiredArgsConstructor;
import org.project.weather.dao.SessionDAO;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SessionTaskService {

    private final SessionDAO sessionDAO;

    @Transactional
    @Scheduled(fixedRateString = "PT5M")
    public void deleteBatchSession() {
        sessionDAO.deleteExpiredSessions();
    }
}