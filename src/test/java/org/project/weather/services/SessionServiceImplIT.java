package org.project.weather.services;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.weather.config.TestConfig;
import org.project.weather.model.Session;
import org.project.weather.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;
import static org.springframework.test.context.jdbc.SqlConfig.TransactionMode.ISOLATED;

@ExtendWith(SpringExtension.class)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = {TestConfig.class})
@DirtiesContext
@TestPropertySource(locations = "classpath:application-test.properties")
public class SessionServiceImplIT {

    private final SessionFactory sessionFactory;
    private final SessionService sessionServiceImpl;

    @Mock
    private HttpServletRequest request;

    @Autowired
    public SessionServiceImplIT(SessionFactory sessionFactory, SessionService sessionServiceImpl) {
        this.sessionFactory = sessionFactory;
        this.sessionServiceImpl = sessionServiceImpl;
    }

    @Test
    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void givenRequest_whenSessionExist_thenReturnsNotEmptyOptional() {
        Cookie cookie = new Cookie("sessionId", "21c01507-86b4-42ed-8ee2-68577e9fe187");
        cookie.setMaxAge(5);
        when(request.getCookies()).thenReturn(new Cookie[]{cookie});

        Optional<Session> s = sessionServiceImpl.getValidSession(request);
        assert s.isPresent();
    }

    @Test
    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/clear_data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/data.sql",
            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
    public void givenSession_whenDeleteSession_thenSetClearedCookie() {
        Session session = new Session();
        session.setId(UUID.fromString("21c01507-86b4-42ed-8ee2-68577e9fe187"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        sessionServiceImpl.deleteSession(session, response);

        Optional<Session> sessionFromDB = Optional.empty();
        org.hibernate.Session s = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = s.beginTransaction();
            sessionFromDB = sessionFactory.getCurrentSession()
                    .createQuery("FROM Session WHERE id = :uuid", Session.class)
                    .setParameter("uuid", "21c01507-86b4-42ed-8ee2-68577e9fe187")
                    .uniqueResultOptional();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            s.close();
        }
        Cookie cookie = response.getCookie("sessionId");

        assert sessionFromDB.isEmpty();
        assert cookie != null;
        assert cookie.getValue().isEmpty();
        assert cookie.getMaxAge() == 0;
    }
// конфликт из за кастом postgre команды
//    @Test
//    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/clear_data.sql",
//            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
//    @Sql(scripts = "/liquibase/h2-scripts/SessionServiceIT/data.sql",
//            executionPhase = BEFORE_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
//    public void givenRequest_whenSessionExpired_thenUpdateSession() throws SystemException {
//        User user = new User();
//        user.setId(1);
//        Session session = new Session(UUID.fromString("21c01507-86b4-42ed-8ee2-68577e9fe187"),
//                user, Timestamp.valueOf(LocalDateTime.now().plusSeconds(SessionProperties.sessionLifetimeSeconds())));
//        user.addSession(session);
//        sessionServiceImpl.updateSession(session, request, response);
//
//        Optional<Session> sessionFromDB = Optional.empty();
//        org.hibernate.Session s = sessionFactory.openSession();
//        Transaction transaction = null;
//        try {
//            transaction = s.beginTransaction();
//            sessionFromDB = sessionFactory.getCurrentSession()
//                    .createQuery("FROM Session WHERE id = :uuid", Session.class)
//                    .setParameter("uuid", "21c01507-86b4-42ed-8ee2-68577e9fe187")
//                    .uniqueResultOptional();
//            transaction.commit();
//        } catch (Exception e) {
//            if (transaction != null) {
//                transaction.rollback();
//            }
//        } finally {
//            s.close();
//        }
//        assert sessionFromDB.isPresent();
//        assert sessionFromDB.get().getExpiresAt().after(Timestamp.valueOf(LocalDateTime.now().plusSeconds(5))) ;
//    }
}