package org.project.weather.services;


import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.weather.config.TestConfig;
import org.project.weather.model.Session;
import org.project.weather.service.SessionTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;
import static org.springframework.test.context.jdbc.SqlConfig.TransactionMode.ISOLATED;

@ExtendWith(SpringExtension.class)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = {TestConfig.class})
@DirtiesContext
@TestPropertySource(locations = "classpath:application-test.properties")
public class SessionTaskServiceIT {

    private final SessionFactory sessionFactory;
    private final SessionTaskService sessionTaskService;

    @Autowired
    public SessionTaskServiceIT(SessionTaskService sessionTaskService, SessionFactory sessionFactory) {
        this.sessionTaskService = sessionTaskService;
        this.sessionFactory = sessionFactory;
    }

    @Test
    @Sql(scripts = "/liquibase/h2-scripts/SessionTaskServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/SessionTaskServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void whenSessionExpired_thenDeleteSessionFromDB() {
        sessionTaskService.deleteBatchSession();

        Optional<Session> sessionFromDB1 = Optional.empty();
        Optional<Session> sessionFromDB2 = Optional.empty();
        org.hibernate.Session s = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = s.beginTransaction();
            sessionFromDB1 = sessionFactory.getCurrentSession()
                    .createQuery("FROM Session WHERE id = :uuid", Session.class)
                    .setParameter("uuid", "21c01507-86b4-42ed-8ee2-68577e9fe187")
                    .uniqueResultOptional();
            sessionFromDB2 = sessionFactory.getCurrentSession()
                    .createQuery("FROM Session WHERE id = :uuid", Session.class)
                    .setParameter("uuid", "21c01507-86b4-42ed-8ee2-68577e9fe181")
                    .uniqueResultOptional();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            s.close();
        }

        assert sessionFromDB1.isEmpty();
        assert sessionFromDB2.isEmpty();
    }
}